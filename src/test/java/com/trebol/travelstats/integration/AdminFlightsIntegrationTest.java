package com.trebol.travelstats.integration;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

class AdminFlightsIntegrationTest extends AbstractIntegrationTest {

    private static final String NOT_ADMIN = "other_user";

    private static final String FLIGHT = "{\"origin\":{\"id\":3408},\"destination\":{\"id\":578},\"carrier\":{\"id\":845},"
            + "\"date\":\"20-09-1997\",\"distance\":1234,\"duration\":\"02:00:00\",\"number\":\"XX1\"}";

    @Override
    protected String getBasePath() {
        return "api";
    }

    @Test
    void userWithoutAdminRoleIsForbidden() {
        createGivenFor(NOT_ADMIN).when().get("/admin/flights")
                                 .then().statusCode(HttpStatus.FORBIDDEN.value());

        createGivenFor(NOT_ADMIN).contentType(ContentType.JSON).body(FLIGHT)
                                 .when().put("/admin/flights/1")
                                 .then().statusCode(HttpStatus.FORBIDDEN.value());

        createGivenFor(NOT_ADMIN).when().delete("/admin/flights/1")
                                 .then().statusCode(HttpStatus.FORBIDDEN.value());

        createGiven().when().get("/flights")
                     .then().body("", hasSize(2));
    }

    @Test
    void adminSeesFlightsWithTheirOwnerNewestFirst() {
        createGiven().when().get("/admin/flights")
                     .then().statusCode(HttpStatus.OK.value())
                     .body("owner", contains("test_user", "test_user"))
                     .body("flight.number", contains("QF543", "AA23"));
    }

    @Test
    void adminEditsFlightKeepingItsOwner() {
        createGiven().contentType(ContentType.JSON).body(FLIGHT)
                     .when().put("/admin/flights/1")
                     .then().statusCode(HttpStatus.NO_CONTENT.value());

        createGiven().when().get("/admin/flights")
                     .then().body("", hasSize(2))
                     .body("find { it.flight.id == 1 }.owner", equalTo("test_user"))
                     .body("find { it.flight.id == 1 }.flight.number", equalTo("XX1"))
                     .body("find { it.flight.id == 1 }.flight.distance", equalTo(1234));
    }

    @Test
    void adminDeletesFlight() {
        createGiven().when().delete("/admin/flights/1")
                     .then().statusCode(HttpStatus.NO_CONTENT.value());

        createGiven().when().get("/admin/flights")
                     .then().body("flight.id", contains(2));
    }

    @Test
    void unknownFlightIsNotFound() {
        createGiven().when().delete("/admin/flights/999")
                     .then().statusCode(HttpStatus.NOT_FOUND.value());
    }
}
