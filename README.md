# qa-automation-suite

A small test suite that keeps my QA work in code: API tests with RestAssured, one Selenium UI test, and a JMeter load plan. Everything runs against local fixtures, so `mvn test` needs no internet and no running server, and gives the same result every time.

![The suite running](docs/preview.gif)

**[Full demo (MP4)](docs/demo.mp4)**

## What this repo demonstrates

- API testing with RestAssured and JUnit 5: status codes, response bodies, headers, and a JSON schema contract check.
- Testing against a stub instead of a live service (WireMock), so the suite is deterministic and does not depend on anyone else's uptime.
- UI testing with Selenium: a login form in headless Chrome, explicit waits instead of `Thread.sleep`.
- Load testing with JMeter: a small plan with response assertions and a response time assertion, runnable headless.
- Test design habits: one behaviour per test, names that say what failed, fixtures kept separate from test logic.

## Stack

| Tool | Version | Used for |
| --- | --- | --- |
| Java | 17 | language level |
| Maven | 3.9+ | build and dependency management |
| JUnit 5 | 5.11.3 | test runner, assertions, tagging |
| RestAssured | 5.5.0 | API requests and assertions |
| json-schema-validator | 5.5.0 | contract check on the JSON payload |
| WireMock | 3.9.1 | local stub API |
| Selenium | 4.25.0 | browser automation |
| JMeter | 5.6.3 | load test plan (run separately) |

## Structure

```
qa-automation-suite/
├── pom.xml
├── LICENSE
├── jmeter/
│   └── user-api-load-test.jmx          JMeter plan: GET + POST against the stub
└── src/
    ├── main/java/com/mostafa/qa/stub/
    │   ├── ApiStubs.java               stub definitions shared by the tests and JMeter
    │   └── StubServer.java             runs the stub on a fixed port (mvn exec:java)
    └── test/
        ├── java/com/mostafa/qa/
        │   ├── api/UserApiTest.java        functional API tests
        │   ├── api/UserContractTest.java   JSON schema contract check
        │   ├── ui/LoginPageTest.java       Selenium tests for the login form
        │   └── support/LocalPageServer.java serves the HTML fixture on a free port
        └── resources/
            ├── schemas/user-schema.json
            ├── web/login.html              the page the UI test drives
            └── simplelogger.properties     keeps the test log readable
```

## The fixture API

`ApiStubs` describes a small user service, and both the JUnit suite and the JMeter plan call it:

| Request | Response |
| --- | --- |
| `GET /api/users/1` | `200` with the user payload |
| `GET /api/users/999` | `404` with `{"error":"USER_NOT_FOUND"}` |
| `POST /api/users` | `201` with a `Location` header and the created user |
| `POST /api/users` with `"name": ""` | `400` with `{"error":"VALIDATION_ERROR","fields":{"name":"must not be blank"}}` |

The stub answers from fixed definitions, not from a database. It exists to test the test code, and to give the load plan a target that cannot fail for reasons outside my control.

## Running the tests

Requirements: JDK 17 or newer, Maven 3.9 or newer.

```bash
mvn test
```

This runs the API and contract tests (5 tests). They start the stub on a free port, run, and shut it down.

```bash
mvn test -Pui
```

This adds the Selenium tests (8 tests in total). They need Google Chrome installed. Selenium Manager downloads the matching ChromeDriver on the first run, so that first run needs network access. The `ui` profile exists because a browser is not something every machine running `mvn test` has.

To run a single class:

```bash
mvn test -Dtest=UserApiTest
```

### Test cases

| Test | What it checks |
| --- | --- |
| `GET /users/1 returns the user` | 200, JSON content type, and the id, name and email in the body |
| `GET /users/999 returns 404 with an error code` | 404 and the `USER_NOT_FOUND` error code |
| `POST /users with valid data returns 201 and a Location header` | 201, the `Location` header, and the created user in the body |
| `POST /users with an empty name returns 400 with the failing field` | 400, the error code, and which field failed |
| `GET /users/1 matches the user schema` | the payload matches `schemas/user-schema.json` |
| `valid credentials show the welcome message` | typing into the form and submitting shows `Welcome, tester` |
| `an empty password shows the required-field message` | the form reports the missing field |
| `a wrong password shows the invalid-credentials message` | the form rejects wrong credentials |

## Running the JMeter plan

The plan needs the stub running, because that is its target.

1. Start the stub in one terminal. Leave it running:

   ```bash
   mvn -q compile exec:java
   ```

   It listens on `http://localhost:8089` and prints the endpoints it serves. Stop it with `Ctrl+C`.

2. Run the plan headless in another terminal:

   ```bash
   jmeter -n -t jmeter/user-api-load-test.jmx -l results.jtl
   ```

   JMeter prints a summary line at the end, and writes every sample to `results.jtl`. Open the `.jtl` in the JMeter GUI (`jmeter -g results.jtl -o report`) if you want the HTML report.

What the plan does: 5 threads, 5 second ramp-up, 3 loops. Each iteration sends `GET /api/users/1` and `POST /api/users`, so 30 requests in total. It asserts `200` and `201`, and that the GET answers within 2 seconds. Those two things, response time and error rate, are what it measures.

The load is deliberately small: this is a smoke-level check of the plan itself, not a capacity test. You can change it without editing the file:

```bash
jmeter -n -t jmeter/user-api-load-test.jmx -l results.jtl -JTHREADS=10 -JLOOPS=5 -JPORT=8089 -JHOST=localhost
```

## What this covers, and what it does not

The API under test is a stub I wrote, so the API tests confirm that the test code behaves and that the payload keeps the shape I documented. They do not exercise a real service, a real database, or real error conditions from a back end. There is no CI pipeline here, no test data management, no parallel execution and no custom reporting layer. The Selenium suite is one page and three cases: it shows the mechanics of driving a browser (headless setup, explicit waits, reading the result) rather than a full regression suite, and it drives a static page rather than a running application. The JMeter plan is a smoke-level check against a stub that returns fixed JSON, so its numbers say nothing about the performance of any real system.

I wrote this at the level I actually work at. My background is manual and functional testing plus the automation I can read and maintain, so this is a clean, honest suite rather than an enterprise framework with page object layers, a custom reporting engine and a mock data factory. Anything beyond that would not be mine.

## License

MIT. See [LICENSE](LICENSE).
