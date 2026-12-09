package com.apitests.tests.posts;

import com.apitests.base.BaseTest;
import com.apitests.base.Groups;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.path.json.JsonPath;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

@Epic("JSONPlaceholder API")
@Feature("Posts")
public class PatchPostTest extends BaseTest {

    private JsonPath readPost(int id) {
        return given()
                .spec(requestSpec)
                .pathParam("id", id)
        .when()
                .get("/posts/{id}")
        .then()
                .spec(ok200)
                .extract().jsonPath();
    }

    @Test(groups = {Groups.SMOKE, Groups.REGRESSION},
          description = "PATCH /posts/1 changes only the title")
    @Story("Update posts (PATCH)")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Only the title is sent. Status 200, the title changes, "
            + "and userId and body are exactly the same as before the PATCH.")
    public void patchTitleOnly() {
        JsonPath before = readPost(1);   

        given()
                .spec(requestSpec)
                .pathParam("id", 1)
                .body(Map.of("title", "Patched title"))   
        .when()
                .patch("/posts/{id}")
        .then()
                .spec(ok200)
                .body("id", equalTo(1))
                .body("title", equalTo("Patched title"))                     // changed
                .body("userId", equalTo(before.getInt("userId")))            // unchanged
                .body("body", equalTo(before.getString("body")))             // unchanged
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "post-schema.json"));
    }

    @Test(groups = {Groups.REGRESSION},
          description = "PATCH /posts/1 changes title and body together")
    @Story("Update posts (PATCH)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Two fields are sent. Both change; id and userId stay the same; the post matches the schema.")
    public void patchTitleAndBody() {
        JsonPath before = readPost(1);

        given()
                .spec(requestSpec)
                .pathParam("id", 1)
                .body(Map.of("title", "New title", "body", "New body"))
        .when()
                .patch("/posts/{id}")
        .then()
                .spec(ok200)
                .body("id", equalTo(1))
                .body("title", equalTo("New title"))
                .body("body", equalTo("New body"))
                .body("userId", equalTo(before.getInt("userId")))
                .body(matchesJsonSchemaInClasspath(SCHEMA_FOLDER + "post-schema.json"));
    }
}