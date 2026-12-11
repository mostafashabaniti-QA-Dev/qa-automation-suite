package com.mostafa.qa.api;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.mostafa.qa.stub.ApiStubs;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Functional tests for the user API, run against the local stub in {@link ApiStubs}.
 * No internet and no running server needed: the stub starts with the test class.
 */
@DisplayName("User API")
class UserApiTest {

    private static WireMockServer stub;

    @BeforeAll
    static void startStub() {
        stub = ApiStubs.startOnFreePort();
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = stub.port();
        RestAssured.basePath = "/api";
    }

    @AfterAll
    static void stopStub() {
        stub.stop();
    }

    @BeforeEach
    void resetStubs() {
        stub.resetAll();
        ApiStubs.registerDefaults(stub);
    }

    @Test
    @DisplayName("GET /users/1 returns the user")
    void getExistingUserReturns200() {
        given()
                .accept(ContentType.JSON)
        .when()
                .get("/users/1")
        .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(1))
                .body("name", equalTo("Ada Lovelace"))
                .body("email", equalTo("ada@example.test"));
    }

    @Test
    @DisplayName("GET /users/999 returns 404 with an error code")
    void getUnknownUserReturns404() {
        given()
                .accept(ContentType.JSON)
        .when()
                .get("/users/999")
        .then()
                .statusCode(404)
                .body("error", equalTo("USER_NOT_FOUND"))
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("POST /users with valid data returns 201 and a Location header")
    void createUserReturns201() {
        String payload = """
                {"name":"Grace Hopper","email":"grace@example.test","role":"developer"}
                """;

        given()
                .contentType(ContentType.JSON)
                .body(payload)
        .when()
                .post("/users")
        .then()
                .statusCode(201)
                .header("Location", equalTo("/api/users/42"))
                .body("id", equalTo(42))
                .body("name", equalTo("Grace Hopper"))
                .body("role", equalTo("developer"));
    }

    @Test
    @DisplayName("POST /users with an empty name returns 400 with the failing field")
    void createUserWithEmptyNameReturns400() {
        String payload = """
                {"name":"","email":"nobody@example.test"}
                """;

        given()
                .contentType(ContentType.JSON)
                .body(payload)
        .when()
                .post("/users")
        .then()
                .statusCode(400)
                .body("error", equalTo("VALIDATION_ERROR"))
                .body("fields.name", equalTo("must not be blank"));
    }
}
