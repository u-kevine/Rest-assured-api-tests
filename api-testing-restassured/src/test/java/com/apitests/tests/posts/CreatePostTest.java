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
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;


@Epic("JSONPlaceholder API")
@Feature("Posts")
public class CreatePostTest extends BaseTest {


    private static final int NEW_POST_ID = 101;

    @Test(groups = {Groups.SMOKE, Groups.REGRESSION},
          description = "POST /posts creates a post and returns it with a new id")
    @Story("Create posts")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Status 201, every field sent comes back unchanged, id is 101, and the post matches the schema.")
    public void createPost() {
        
        Post newPost = new Post(1, "My first REST Assured post", "Learning API testing");

        given()
                .spec(requestSpec)
                .body(newPost)                    
        .when()
                .post("/posts")
        .then()
                .spec(created201)                 
                .body("id", equalTo(NEW_POST_ID))
                .body("userId", equalTo(newPost.getUserId()))
                .body("title", equalTo(newPost.getTitle()))
                .body("body", equalTo(newPost.getBody()))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "post-schema.json"));
    }

    @DataProvider(name = "newPosts")
    public Object[][] newPosts() {
        return new Object[][]{
                {1, "Short title", "Short body"},
                {5, "Title with numbers 123", "Body with symbols !@#$%&*()"},
                {10, "Títle wïth accents and émojis ✓", "Line one\nLine two"}
        };
    }

    @Test(dataProvider = "newPosts", groups = {Groups.REGRESSION},
          description = "POST /posts works for different data")
    @Story("Create posts")
    @Severity(SeverityLevel.NORMAL)
    @Description("Data-driven: for each data row, status 201, id 101, all fields echoed exactly, schema matches.")
    public void createPostWithDifferentData(int userId, String title, String body) {
        Post newPost = new Post(userId, title, body);

        given()
                .spec(requestSpec)
                .body(newPost)
        .when()
                .post("/posts")
        .then()
                .spec(created201)
                .body("id", equalTo(NEW_POST_ID))
                .body("userId", equalTo(userId))
                .body("title", equalTo(title))
                .body("body", equalTo(body))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "post-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION, Groups.NEGATIVE},
          description = "POST /posts with an empty body {}")
    @Story("Create posts - invalid input")
    @Severity(SeverityLevel.NORMAL)
    @Description("Negative. Expected from a real API: 400 Bad Request. "
            + "JSONPlaceholder (no validation): 201 with only the new id and no other fields.")
    public void createPostWithEmptyBody() {
        given()
                .spec(requestSpec)
                .body("{}")                       
        .when()
                .post("/posts")
        .then()
                .spec(created201)
                .body("id", equalTo(NEW_POST_ID))
                .body("size()", equalTo(1))       
                .body("$", not(hasKey("title")))
                .body("$", not(hasKey("userId")));
    }

    @Test(groups = {Groups.REGRESSION, Groups.NEGATIVE},
          description = "POST /posts with required fields missing")
    @Story("Create posts - invalid input")
    @Severity(SeverityLevel.NORMAL)
    @Description("Negative: only a title is sent (no userId, no body). Expected from a real API: 400. "
            + "JSONPlaceholder: 201, echoes the title, and the missing fields stay missing.")
    public void createPostWithMissingFields() {
        given()
                .spec(requestSpec)
                .body("{\"title\": \"Only a title\"}")
        .when()
                .post("/posts")
        .then()
                .spec(created201)
                .body("id", equalTo(NEW_POST_ID))
                .body("title", equalTo("Only a title"))
                .body("$", not(hasKey("userId")))
                .body("$", not(hasKey("body")));
    }

    @Test(groups = {Groups.REGRESSION, Groups.NEGATIVE},
          description = "POST /posts with wrong data types")
    @Story("Create posts - invalid input")
    @Severity(SeverityLevel.NORMAL)
    @Description("Negative: userId is text and title is a number. Expected from a real API: 400. "
            + "JSONPlaceholder: 201 and stores the wrong types as sent, so the post no longer matches the schema.")
    public void createPostWithWrongTypes() {
        given()
                .spec(requestSpec)
                .body("{\"userId\": \"abc\", \"title\": 12345, \"body\": true}")
        .when()
                .post("/posts")
        .then()
                .spec(created201)
                .body("id", equalTo(NEW_POST_ID))
                .body("userId", equalTo("abc"))   
                .body("title", equalTo(12345))    
                .body("body", equalTo(true))
                .body(not(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "post-schema.json")));
    }
}