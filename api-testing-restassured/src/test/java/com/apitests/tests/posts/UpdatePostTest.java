package com.apitests.tests.posts;

import com.apitests.base.BaseTest;
import com.apitests.base.Groups;
import com.apitests.models.Post;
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
@Feature("Posts")
public class UpdatePostTest extends BaseTest {

    @Test(groups = {Groups.SMOKE, Groups.REGRESSION},
          description = "PUT /posts/1 replaces the post")
    @Story("Update posts (PUT)")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Status 200, every field comes back with the new value, and the post matches the schema.")
    public void updatePost() {
        Post updatedPost = new Post(1, 1, "Updated title", "Updated body text");

        given()
                .spec(requestSpec)
                .pathParam("id", 1)
                .body(updatedPost)
        .when()
                .put("/posts/{id}")
        .then()
                .spec(ok200)
                .body("id", equalTo(1))
                .body("userId", equalTo(1))
                .body("title", equalTo("Updated title"))
                .body("body", equalTo("Updated body text"))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "post-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION, Groups.NEGATIVE},
          description = "PUT /posts/9999 on a post that does not exist")
    @Story("Update posts (PUT)")
    @Severity(SeverityLevel.MINOR)
    @Description("Negative: updating a post that does not exist must fail with 404 Not Found "
            + "and an empty JSON object {}, and must NOT pretend the update worked.")
    public void updatePostThatDoesNotExist() {
        Post updatedPost = new Post(9999, 1, "Nobody", "Nothing");

        given()
                .spec(requestSpec)
                .pathParam("id", 9999)
                .body(updatedPost)
        .when()
                .put("/posts/{id}")
        .then()
                .spec(notFound404);   
    }
}