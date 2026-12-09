package com.apitests.tests.comments;

import com.apitests.base.BaseTest;
import com.apitests.base.Groups;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;


@Epic("JSONPlaceholder API")
@Feature("Comments")
public class CommentsTest extends BaseTest {

    @Test(groups = {Groups.SMOKE, Groups.REGRESSION},
          description = "GET /comments returns all 500 comments")
    @Story("Read comments")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Status 200, 500 comments, and every comment matches the comment schema.")
    public void getAllComments() {
        given()
                .spec(requestSpec)
        .when()
                .get("/comments")
        .then()
                .spec(ok200)
                .body("size()", equalTo(500))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "comments-list-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION},
          description = "GET /comments?postId=1 returns the 5 comments of post 1")
    @Story("Read comments")
    @Severity(SeverityLevel.NORMAL)
    @Description("Filtering by postId gives 5 comments, all for post 1, all matching the schema. "
            + "It must give the same comments as GET /posts/1/comments.")
    public void getCommentsByPostId() {
        given()
                .spec(requestSpec)
                .queryParam("postId", 1)
        .when()
                .get("/comments")
        .then()
                .spec(ok200)
                .body("size()", equalTo(5))
                .body("postId", everyItem(equalTo(1)))
                .body("id", contains(1, 2, 3, 4, 5))     
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "comments-list-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION},
          description = "GET /comments/1 returns comment 1")
    @Story("Read comments")
    @Severity(SeverityLevel.NORMAL)
    @Description("One comment: right id and post, a valid-looking email, non-empty text, matches the schema.")
    public void getSingleComment() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get("/comments/{id}")
        .then()
                .spec(ok200)
                .body("id", equalTo(1))
                .body("postId", equalTo(1))
                .body("email", matchesPattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))   
                .body("name", not(emptyOrNullString()))
                .body("body", not(emptyOrNullString()))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "comment-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION},
          description = "POST /comments creates a comment")
    @Story("Create comments")
    @Severity(SeverityLevel.NORMAL)
    @Description("Status 201, new id 501 (there are 500 comments), every field echoed, schema matches.")
    public void createComment() {
        Map<String, Object> newComment = Map.of(
                "postId", 1,
                "name", "Great post",
                "email", "tester@example.com",
                "body", "Thanks for sharing!"
        );

        given()
                .spec(requestSpec)
                .body(newComment)
        .when()
                .post("/comments")
        .then()
                .spec(created201)
                .body("id", equalTo(501))
                .body("postId", equalTo(1))
                .body("name", equalTo("Great post"))
                .body("email", equalTo("tester@example.com"))
                .body("body", equalTo("Thanks for sharing!"))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "comment-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION, Groups.NEGATIVE},
          description = "GET /comments/9999 returns 404 Not Found")
    @Story("Read comments")
    @Severity(SeverityLevel.NORMAL)
    @Description("Negative: a comment that does not exist gives 404 and {}.")
    public void getCommentThatDoesNotExist() {
        given()
                .spec(requestSpec)
                .pathParam("id", 9999)
        .when()
                .get("/comments/{id}")
        .then()
                .spec(notFound404);
    }
}