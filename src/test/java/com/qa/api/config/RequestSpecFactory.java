package com.qa.api.config;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RequestSpecFactory {

    public static RequestSpecification getRequestSpec(){
           return RestAssured.given()
                    .baseUri(APIConfig.BASE_URL)
                    .contentType(ContentType.JSON);

    }
}

