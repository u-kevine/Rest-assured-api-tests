package com.apitests.tests.users;

import com.apitests.base.BaseTest;
import com.apitests.base.Groups;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;


@Epic("JSONPlaceholder API")
@Feature("Users")
public class UsersTest extends BaseTest {

    @Test(groups = {Groups.SMOKE, Groups.REGRESSION},
          description = "GET /users returns all 10 users")
    @Story("Read users")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Status 200, 10 users, unique usernames, and every user matches the nested user schema.")
    public void getAllUsers() {
        given()
                .spec(requestSpec)
        .when()
                .get("/users")
        .then()
                .spec(ok200)
                .body("size()", equalTo(10))
                .body("username.unique().size()", equalTo(10))   // no two users share a username
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "users-list-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION},
          description = "GET /users/1 returns user 1 with nested address and company")
    @Story("Read users")
    @Severity(SeverityLevel.NORMAL)
    @Description("Checks top-level and nested fields (address.city, address.geo.lat, company.name) and the schema.")
    public void getSingleUser() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get("/users/{id}")
        .then()
                .spec(ok200)
                .body("id", equalTo(1))
                .body("username", equalTo("Bret"))
                .body("email", containsString("@"))
                .body("address.city", not(emptyOrNullString()))          
                .body("address.geo.lat", not(emptyOrNullString()))       
                .body("company.name", not(emptyOrNullString()))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "user-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION},
          description = "GET /users?username=Bret finds exactly one user")
    @Story("Read users")
    @Severity(SeverityLevel.NORMAL)
    @Description("Filtering by a text field: exactly one user comes back and it is user 1.")
    public void getUserByUsername() {
        given()
                .spec(requestSpec)
                .queryParam("username", "Bret")
        .when()
                .get("/users")
        .then()
                .spec(ok200)
                .body("size()", equalTo(1))
                .body("[0].id", equalTo(1))
                .body("[0].username", equalTo("Bret"))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "users-list-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION},
          description = "GET /users/1/posts returns the 10 posts of user 1")
    @Story("Read users")
    @Severity(SeverityLevel.NORMAL)
    @Description("Link between resources: user 1's posts all have userId 1 and match the post schema.")
    public void getPostsOfUser() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get("/users/{id}/posts")
        .then()
                .spec(ok200)
                .body("size()", equalTo(10))
                .body("userId", everyItem(equalTo(1)))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "posts-list-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION, Groups.NEGATIVE},
          description = "GET /users/9999 returns 404 Not Found")
    @Story("Read users")
    @Severity(SeverityLevel.NORMAL)
    @Description("Negative: a user that does not exist gives 404 and {}.")
    public void getUserThatDoesNotExist() {
        given()
                .spec(requestSpec)
                .pathParam("id", 9999)
        .when()
                .get("/users/{id}")
        .then()
                .spec(notFound404);
    }

    @Test(groups = {Groups.REGRESSION, Groups.NEGATIVE},
          description = "GET /users?username=NoSuchUser returns an empty list")
    @Story("Read users")
    @Severity(SeverityLevel.MINOR)
    @Description("Negative: a filter that matches nothing gives 200 and an empty list [] (not 404).")
    public void getUserByUnknownUsername() {
        given()
                .spec(requestSpec)
                .queryParam("username", "NoSuchUser")
        .when()
                .get("/users")
        .then()
                .spec(ok200)
                .body("size()", equalTo(0));
    }
}