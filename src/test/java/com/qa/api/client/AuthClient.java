package com.qa.api.client;
import com.qa.api.config.APIConfig;
import com.qa.api.endpoints.BookingEndpoints;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.given;

public class AuthClient {
    public String getToken()
    {
        String credentials="""
                {
                    "username": "admin",
                    "password": "password123"
                }
                """;
        return given()
                .baseUri(APIConfig.BASE_URL)
                .contentType(ContentType.JSON)
                .body(credentials)
                .when()
                .post(BookingEndpoints.AUTH)
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }
}
