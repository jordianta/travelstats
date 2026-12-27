package com.trebol.travelstats.integration;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.hamcrest.Matchers.hasSize;

class UserDataIsolationIntegrationTest extends AbstractIntegrationTest {

    private static final String OTHER_USER = "other_user";

    @Override
    protected String getBasePath() {
        return "api";
    }

    @Test
    void userCannotSeeOrDeleteFlightsOfAnotherUser() {
        createGivenFor(OTHER_USER).when().get("/flights")
                                  .then().statusCode(HttpStatus.OK.value()).body("", hasSize(0));

        createGivenFor(OTHER_USER).when().delete("/flights/1")
                                  .then().statusCode(HttpStatus.OK.value());

        createGiven().when().get("/flights")
                     .then().body("", hasSize(2));
    }

    @Test
    void placesArePrivate() {
        createGiven().contentType(ContentType.JSON)
                     .body("{\"name\":\"Home\",\"latitude\":41.3,\"longitude\":2.0}")
                     .when().post("/places")
                     .then().statusCode(HttpStatus.OK.value());

        createGiven().when().get("/places")
                     .then().body("", hasSize(1));

        createGivenFor(OTHER_USER).when().get("/places")
                                  .then().body("", hasSize(0));
    }
}
