# REST Assured API Tests

Automated API tests for [JSONPlaceholder](https://jsonplaceholder.typicode.com/) with
Java 17, Maven, REST Assured, TestNG, Allure, Docker and GitHub Actions.

- **Requests:** GET, POST, PUT, PATCH, DELETE
- **Resources:** `/posts`, `/users`, `/comments`
- **Checks:** status codes, response bodies, headers, JSON schema, response time
- **TestNG groups:** `smoke`, `regression`, `negative`, `performance`
- **Test plan:** [`api-testing-restassured/docs/TEST_PLAN.md`](api-testing-restassured/docs/TEST_PLAN.md)

## Run locally

```powershell
cd api-testing-restassured
mvn clean test                                  # regression suite (default)
mvn clean test -Dsuite=testng-smoke.xml         # smoke suite
mvn clean test -Dsuite=testng-performance.xml   # response-time checks
mvn allure:serve                                # open the Allure report
```

## Run in Docker

```powershell
cd api-testing-restassured
docker build -t api-tests .
docker run --rm api-tests
```

## CI/CD

Every push to `main` runs the GitHub Actions pipeline: tests, Allure report published to
GitHub Pages, response-time checks, a Docker run, and an email (and optional Slack) notification
that lists every passed and failed test.

Failing tests **do not break the pipeline**: they are reported in the notification, the Allure
report and the run's Summary tab. The pipeline only fails when the tests cannot run at all
(for example, the code does not compile).
