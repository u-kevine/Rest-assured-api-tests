# REST Assured API Tests

Automated API tests for [JSONPlaceholder](https://jsonplaceholder.typicode.com/) with
Java 17, Maven, REST Assured, TestNG, Allure, Docker and GitHub Actions.

- Project and full step-by-step guide: [`api-testing-restassured/README.md`](api-testing-restassured/README.md)
- Test plan: [`api-testing-restassured/docs/TEST_PLAN.md`](api-testing-restassured/docs/TEST_PLAN.md)
- CI/CD pipeline: [`.github/workflows/api-tests.yml`](.github/workflows/api-tests.yml)

Quick start:

```powershell
cd api-testing-restassured
mvn clean test        # run the tests
mvn allure:serve      # open the Allure report
```
