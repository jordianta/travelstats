package com.trebol.travelstats.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.hamcrest.Matchers.containsString;

class AdminExportIntegrationTest extends AbstractIntegrationTest {

    @Override
    protected String getBasePath() {
        return "api/admin/export";
    }

    @Test
    void userWithoutAdminRoleIsForbidden() {
        createGivenFor("other_user").when().get()
                                    .then().statusCode(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void adminDownloadsTheData() {
        createGiven().accept("*/*").when().get()
                     .then().statusCode(HttpStatus.OK.value())
                     .header("Content-Disposition", containsString(".sql"))
                     .body(containsString("AA23"));
    }
}
