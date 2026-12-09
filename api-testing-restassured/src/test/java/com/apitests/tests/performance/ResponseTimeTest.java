package com.apitests.tests.performance;

import com.apitests.base.BaseTest;
import com.apitests.base.Groups;
import com.apitests.config.Config;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.lessThan;


@Epic("JSONPlaceholder API")
@Feature("Performance")
public class ResponseTimeTest extends BaseTest {

    @DataProvider(name = "endpoints")
    public Object[][] endpoints() {
        return new Object[][]{
                {"/posts"},
                {"/posts/1"},
                {"/users"},
                {"/comments?postId=1"}
        };
    }

    @Test(dataProvider = "endpoints", groups = {Groups.PERFORMANCE},
          description = "GET answers within the allowed time")
    @Severity(SeverityLevel.MINOR)
    @Description("Each endpoint must answer with 200 within maxResponseTimeMs (default 10 seconds).")
    public void respondsInTime(String endpoint) {
        given()
                .spec(requestSpec)
        .when()
                .get(endpoint)
        .then()
                .spec(ok200)
                .time(lessThan(Config.maxResponseTimeMs()));
    }
}