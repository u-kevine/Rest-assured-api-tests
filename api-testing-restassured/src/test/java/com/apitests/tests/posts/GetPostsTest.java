package com.apitests.tests.posts;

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
@Feature("Posts")
public class GetPostsTest extends BaseTest {

    @Test(groups = {Groups.SMOKE, Groups.REGRESSION},
          description = "GET /posts returns all 100 posts")
    @Story("Read posts")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Status 200, JSON, exactly 100 posts with ids 1 to 100, and every post matches the schema.")
    public void getAllPosts() {
        given()
                .spec(requestSpec)
        .when()
                .get("/posts")
        .then()
                .spec(ok200)
                .body("size()", equalTo(100))
                .body("[0].id", equalTo(1))
                .body("[99].id", equalTo(100))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "posts-list-schema.json"));
    }

    @Test(groups = {Groups.SMOKE, Groups.REGRESSION},
          description = "GET /posts/1 returns the post with id 1")
    @Story("Read posts")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Status 200, the right id and user, non-empty title and body, and the post matches the schema.")
    public void getSinglePost() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)                    
        .when()
                .get("/posts/{id}")
        .then()
                .spec(ok200)
                .body("id", equalTo(1))
                .body("userId", equalTo(1))
                .body("title", not(emptyOrNullString()))
                .body("body", not(emptyOrNullString()))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "post-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION},
          description = "GET /posts/1 sends the expected response headers")
    @Story("Response headers")
    @Severity(SeverityLevel.NORMAL)
    @Description("Checks headers beyond Content-Type: character set, caching, CORS, security and ETag. "
            + "These are what JSONPlaceholder sends today; another environment may differ.")
    public void getPostHeaders() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get("/posts/{id}")
        .then()
                .spec(ok200)
                .header("Content-Type", containsStringIgnoringCase("charset=utf-8"))   // text encoding
                .header("Cache-Control", containsString("max-age"))                    // answer may be cached
                .header("Access-Control-Allow-Credentials", equalTo("true"))           // CORS: browsers may call it
                .header("X-Content-Type-Options", equalTo("nosniff"))                  // security header
                .header("ETag", not(emptyOrNullString()));                             // version tag of the data
    }

    @Test(groups = {Groups.REGRESSION},
          description = "GET /posts?userId=1 returns only the 10 posts of user 1")
    @Story("Read posts")
    @Severity(SeverityLevel.NORMAL)
    @Description("Filtering with a query parameter: 10 posts, every one belongs to user 1, all match the schema.")
    public void getPostsByUser() {
        given()
                .spec(requestSpec)
                .queryParam("userId", 1)              
        .when()
                .get("/posts")
        .then()
                .spec(ok200)
                .body("size()", equalTo(10))
                .body("userId", everyItem(equalTo(1))) 
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "posts-list-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION},
          description = "GET /posts/1/comments returns the 5 comments of post 1")
    @Story("Read posts")
    @Severity(SeverityLevel.NORMAL)
    @Description("Nested resource: 5 comments, all belong to post 1, all have an email, all match the comment schema.")
    public void getCommentsOfPost() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .get("/posts/{id}/comments")
        .then()
                .spec(ok200)
                .body("size()", equalTo(5))
                .body("postId", everyItem(equalTo(1)))
                .body("email", everyItem(containsString("@")))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "comments-list-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION, Groups.NEGATIVE},
          description = "GET /posts/9999 returns 404 Not Found")
    @Story("Read posts")
    @Severity(SeverityLevel.NORMAL)
    @Description("Negative: a post that does not exist gives 404 and an empty JSON object {}.")
    public void getPostThatDoesNotExist() {
        given()
                .spec(requestSpec)
                .pathParam("id", 9999)
        .when()
                .get("/posts/{id}")
        .then()
                .spec(notFound404);   
    }
}