package com.apitests.base;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;

public class BaseTest {

    protected static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    protected static final String SCHEMA_FOLDER = "schemas/";


    @BeforeClass
    public void setUp() {
        RestAssured.requestSpecification = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();

        // If a test fails, print the request and response in the console to help debugging.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}
