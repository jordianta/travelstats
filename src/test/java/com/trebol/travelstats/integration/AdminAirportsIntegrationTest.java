package com.trebol.travelstats.integration;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

class AdminAirportsIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    protected String getBasePath() {
        return "api";
    }

    // The test data has explicit ids, so new airports must start after them
    @BeforeEach
    void restartAirportIds() {
        jdbcTemplate.execute("ALTER TABLE airport ALTER COLUMN id RESTART WITH 100000");
    }

    @Test
    void userWithoutAdminRoleIsForbidden() {
        createGivenFor("other_user").when().delete("/admin/airports/578")
                                    .then().statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void airportWithFlightsIsHiddenButKept() {
        createGiven().when().delete("/admin/airports/578")
                     .then().statusCode(HttpStatus.NO_CONTENT.value());

        createGiven().when().get("/airports")
                     .then().body("id", not(hasItem(578)));
        createGiven().when().get("/flights")
                     .then().body("origin.id", hasItem(578));
        createGiven().contentType(ContentType.JSON)
                     .body("{\"origin\":{\"id\":578},\"destination\":{\"id\":3408},\"carrier\":{\"id\":209},"
                             + "\"date\":\"01-01-2020\",\"distance\":1,\"duration\":\"01:00:00\"}")
                     .when().post("/flights")
                     .then().statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void createsAirportAndSoftDeletesItWithoutFlights() {
        createGiven().contentType(ContentType.JSON)
                     .body("{\"name\":\"Test\",\"city\":\"Test\",\"iataCode\":\"qqq\",\"latitude\":1,"
                             + "\"longitude\":2,\"country\":{\"id\":"
                             + jdbcTemplate.queryForObject("SELECT MIN(id) FROM country", Long.class) + "}}")
                     .when().post("/admin/airports")
                     .then().statusCode(HttpStatus.CREATED.value());

        createGiven().when().get("/airports")
                     .then().body("iataCode", hasItem("QQQ"));

        createGiven().when().delete("/admin/airports/100000")
                     .then().statusCode(HttpStatus.NO_CONTENT.value());

        createGiven().when().get("/airports")
                     .then().body("id", not(hasItem(100000)));
        createGiven().when().get("/admin/airports/deleted")
                     .then().body("id", hasItem(100000));
    }

    @Test
    void deletedAirportCanBeListedAndRestored() {
        createGiven().when().get("/admin/airports/578/flights")
                     .then().body("flight.number", hasItem("AA23"))
                     .body("owner", hasItem("test_user"));

        createGiven().when().delete("/admin/airports/578")
                     .then().statusCode(HttpStatus.NO_CONTENT.value());
        createGiven().when().get("/admin/airports/deleted")
                     .then().body("id", hasItem(578));

        createGiven().when().post("/admin/airports/578/restore")
                     .then().statusCode(HttpStatus.NO_CONTENT.value());
        createGiven().when().get("/airports")
                     .then().body("id", hasItem(578));
    }
}
