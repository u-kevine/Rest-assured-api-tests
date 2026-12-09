package com.apitests.base;

import com.apitests.config.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.testng.annotations.BeforeSuite;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;


public abstract class BaseTest {

    protected static final String SCHEMA_FOLDER = "schemas/";

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification jsonResponse;
    protected static ResponseSpecification ok200;
    protected static ResponseSpecification created201;
    protected static ResponseSpecification notFound404;

    @BeforeSuite(alwaysRun = true)
    public void buildSpecifications() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())   
                .build();

        jsonResponse = new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)  
                .expectHeader("Date", not(emptyOrNullString()))  
                .build();

        ok200 = new ResponseSpecBuilder()
                .addResponseSpecification(jsonResponse)
                .expectStatusCode(200)
                .build();

        created201 = new ResponseSpecBuilder()
                .addResponseSpecification(jsonResponse)
                .expectStatusCode(201)
                .build();

        notFound404 = new ResponseSpecBuilder()
                .addResponseSpecification(jsonResponse)
                .expectStatusCode(404)
                .expectBody(equalTo("{}"))
                .build();

        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}