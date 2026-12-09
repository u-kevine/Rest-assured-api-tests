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
import static org.hamcrest.Matchers.equalTo;


@Epic("JSONPlaceholder API")
@Feature("Posts")
public class DeletePostTest extends BaseTest {

    @Test(groups = {Groups.SMOKE, Groups.REGRESSION},
          description = "DELETE /posts/1 deletes the post")
    @Story("Delete posts")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Status 200, JSON, and an empty body {}.")
    public void deletePost() {
        given()
                .spec(requestSpec)
                .pathParam("id", 1)
        .when()
                .delete("/posts/{id}")
        .then()
                .spec(ok200)
                .body(equalTo("{}"));
    }

    @Test(groups = {Groups.REGRESSION, Groups.NEGATIVE},
          description = "DELETE /posts/9999 on a post that does not exist")
    @Story("Delete posts")
    @Severity(SeverityLevel.MINOR)
    @Description("Negative. Expected from a real API: 404 Not Found. "
            + "JSONPlaceholder does not check if the post exists and answers 200 with {}. "
            + "The test asserts that exact behaviour, so any change is noticed.")
    public void deletePostThatDoesNotExist() {
        given()
                .spec(requestSpec)
                .pathParam("id", 9999)
        .when()
                .delete("/posts/{id}")
        .then()
                .spec(ok200)              
                .body(equalTo("{}"));
    }
}