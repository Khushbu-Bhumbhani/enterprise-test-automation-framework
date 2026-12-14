package com.qa.api.client;
import com.qa.api.config.APIConfig;
import com.qa.api.endpoints.BookingEndpoints;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthClient {
    public Response authenticate(String username,String password)
    {
        Map<String,Object> credentials = new HashMap<>();
        credentials.put("username",username);
        credentials.put("password",password);

        return given()
                .baseUri(APIConfig.BASE_URL)
                .contentType(ContentType.JSON)
                .body(credentials)
                .when()
                .post(BookingEndpoints.AUTH)

                ;
    }
}
