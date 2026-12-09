# API Testing with REST Assured – Step-by-Step Guide (Windows + VS Code)

Automated tests for the [JSONPlaceholder](https://jsonplaceholder.typicode.com/) API using
**Java 17, Maven, REST Assured, TestNG, Allure, Docker and GitHub Actions**.

The tests cover **GET, POST, PUT and DELETE** and check **status codes, response bodies, headers and JSON schema**.

---

## What is in this project

```
your-repo/                              <- your GitHub repository (root)
├── .github/
│   └── workflows/
│       └── api-tests.yml               <- CI/CD pipeline (GitHub Actions)
├── .gitignore                          <- files Git should ignore (e.g. target/)
└── api-testing-restassured/            <- the Maven project (this folder)
    ├── pom.xml                         <- Maven "recipe": Java version, libraries, plugins
    ├── testng.xml                      <- which test classes TestNG runs
    ├── Dockerfile                      <- how to build the Docker image
    ├── .dockerignore
    ├── README.md                       <- this guide
    ├── docs/
    │   └── TEST_PLAN.md                <- the test plan
    └── src/test/
        ├── java/com/apitests/
        │   ├── base/BaseTest.java      <- shared settings (base URL, JSON, Allure)
        │   ├── models/Post.java        <- a "Post" object we send in POST/PUT
        │   └── tests/
        │       ├── GetPostsTest.java   <- GET tests
        │       ├── CreatePostTest.java <- POST tests
        │       ├── UpdatePostTest.java <- PUT tests
        │       └── DeletePostTest.java <- DELETE tests
        └── resources/
            ├── allure.properties       <- where Allure saves results
            └── schemas/
                ├── post-schema.json        <- shape of ONE post
                └── posts-list-schema.json  <- shape of a LIST of posts
```

> **Important:** `.github/` must sit at the **root** of the repository (not inside
> `api-testing-restassured/`), otherwise GitHub will not find the pipeline.

---

## Step 1 – Install the tools (one time only)

Open **PowerShell** (Start menu → type `PowerShell`). After each install, **close and reopen PowerShell**.

| Tool | Why you need it | How to install |
|------|-----------------|----------------|
| **Java JDK 17** | Runs the Java code | `winget install EclipseAdoptium.Temurin.17.JDK` |
| **Maven** | Downloads libraries and runs the tests | See 1a below |
| **Git** | Version control | `winget install Git.Git` |
| **Docker Desktop** | Runs tests in a container | `winget install Docker.DockerDesktop` (restart PC after) |
| **VS Code** | Editor | `winget install Microsoft.VisualStudioCode` |

### 1a. Install Maven (manual, 2 minutes)
1. Download the **Binary zip archive** from <https://maven.apache.org/download.cgi>.
2. Unzip it to `C:\Program Files\Maven` (you should see a `bin` folder inside, e.g. `C:\Program Files\Maven\apache-maven-3.9.x\bin`).
3. Press **Start** → type **"environment variables"** → *Edit the system environment variables* → **Environment Variables…**
4. Under *System variables*:
   - Click **New** → Name: `JAVA_HOME` → Value: your JDK folder, e.g. `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot` (skip if it already exists).
   - Select **Path** → **Edit** → **New** → paste the Maven `bin` folder path.
5. Click **OK** on all windows, then reopen PowerShell.

### 1b. Check everything works
```powershell
java -version      # should say 17
mvn -v             # should show Maven 3.9.x and Java 17
git --version
docker --version
```

### 1c. VS Code extensions
In VS Code press `Ctrl+Shift+X` and install:
- **Extension Pack for Java** (Microsoft) – Java support and a test runner
- **Docker** (Microsoft) – optional, helps with Dockerfiles
- **GitHub Actions** (GitHub) – optional, helps with the pipeline file

---

## Step 2 – Create the GitHub repository and open it in VS Code

1. On <https://github.com> click **New repository** → name it (e.g. `rest-assured-api-tests`) → **Public** → tick **Add a README** → **Create**.
2. Click the green **Code** button → copy the HTTPS link.
3. In PowerShell, go to where you keep projects and clone it:
   ```powershell
   cd $HOME\Documents
   git clone https://github.com/<your-username>/rest-assured-api-tests.git
   cd rest-assured-api-tests
   code .
   ```
   VS Code opens the repository folder.

---

## Step 3 – Add the project files

**Option A (fastest):** unzip the project you were given and copy these into your repository folder:
- the `api-testing-restassured` folder
- the `.github` folder
- the `.gitignore` file

**Option B (build it yourself):** in VS Code's Explorer, create the folders and files exactly as shown in
*What is in this project* above, and paste the content of each file.

What each part does (in simple words):
- **`BaseTest.java`** – runs before the tests. Sets the API address once, says "we send and receive JSON",
  and adds Allure so every request/response appears in the report. All test classes `extend BaseTest`.
- **Test classes** – every test reads like a sentence:
  ```java
  given()                      // set up the request
  .when().get("/posts/1")      // send it
  .then().statusCode(200)      // check the answer
         .body("id", equalTo(1));
  ```
- **`Post.java`** – a small Java class. REST Assured turns it into JSON automatically when we send it.
- **Schemas (`.json`)** – describe the *shape* of the data (which fields, which types).
  `matchesJsonSchemaInClasspath(...)` compares the response against them.
- **`testng.xml`** – the list of test classes to run.
- **`pom.xml`** – the libraries (REST Assured, TestNG, Allure…) and plugins Maven uses.

---

## Step 4 – Run the tests locally

In VS Code open a terminal (**Terminal → New Terminal**) and run:

```powershell
cd api-testing-restassured
mvn clean test
```

- The **first run** downloads all libraries – it can take a few minutes.
- At the end you should see something like `Tests run: 12, Failures: 0` and **BUILD SUCCESS**.
- You can also run one class from VS Code: open a test file and click the green ▶ next to the class or a method.

---

## Step 5 – Generate the Allure report

Still inside `api-testing-restassured`:

```powershell
mvn allure:serve
```

This builds the report and **opens it in your browser** (press `Ctrl+C` in the terminal to stop it).
You will see each test, its severity, and the request/response attachments.

To create the report files without opening them (e.g. to submit):
```powershell
mvn allure:report
```
The report is saved in `target\site\allure-maven-plugin\`.
*Tip:* opening `index.html` directly by double-click shows a blank page – use `mvn allure:serve` to view it.

> The plugin downloads Allure itself, so you do **not** need to install Allure separately.

---

## Step 6 – Run the tests in Docker

Make sure **Docker Desktop is running** (whale icon in the taskbar). Then, inside `api-testing-restassured`:

```powershell
# 1. Build the image (a ready-made "box" with Java, Maven and our tests)
docker build -t api-tests .

# 2. Run the tests inside a container
docker run --rm api-tests
```

To keep the results on your PC (so you can open the Allure report afterwards):
```powershell
docker run --rm -v "${PWD}/target:/app/target" api-tests
mvn allure:serve
```

---

## Step 7 – Push to GitHub and run the CI/CD pipeline

1. In the repository root (`cd ..` if you are inside `api-testing-restassured`):
   ```powershell
   git add .
   git commit -m "Add REST Assured API test project"
   git push
   ```
2. On GitHub open the **Actions** tab – the **API Tests** workflow starts automatically. It has 3 jobs:
   - **test** – runs `mvn clean test` and builds the Allure report
   - **publish-report** – puts the Allure report online (GitHub Pages)
   - **docker** – builds the Docker image and runs the tests inside it
3. **Turn on GitHub Pages once** so the report can be published:
   *Settings → Pages → Build and deployment → Source: **GitHub Actions***.
   Then re-run the workflow (*Actions → API Tests → Run workflow*).
4. When it finishes:
   - The report link appears on the **publish-report** job (e.g. `https://<your-username>.github.io/rest-assured-api-tests/`).
   - The report is also downloadable under **Artifacts** at the bottom of the run page (`allure-report`).

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `mvn` / `java` is not recognized | Reopen PowerShell; check `JAVA_HOME` and the Maven `bin` folder in **Path** (Step 1a). |
| `release version 17 not supported` | Maven is using an older Java. Set `JAVA_HOME` to the JDK 17 folder. |
| Tests fail with timeouts / `UnknownHostException` | No internet, or a proxy/firewall blocks `jsonplaceholder.typicode.com`. |
| Allure page is blank | Use `mvn allure:serve` instead of double-clicking `index.html`. |
| `docker: error during connect` | Start Docker Desktop and wait until it says "Engine running". |
| `publish-report` job fails | Turn on GitHub Pages with Source = **GitHub Actions** (Step 7.3). |

---

## Notes about the API

JSONPlaceholder is a **fake** API: it answers as if data was saved, but nothing really changes.
- `POST /posts` always returns `id: 101`.
- `PUT /posts/9999` (a post that does not exist) returns **500**; a real API would normally return 404.
  The test only checks that it does **not** return 200.
- `DELETE /posts/1` returns `200` with an empty object `{}`.

The test plan is in [`docs/TEST_PLAN.md`](docs/TEST_PLAN.md).
