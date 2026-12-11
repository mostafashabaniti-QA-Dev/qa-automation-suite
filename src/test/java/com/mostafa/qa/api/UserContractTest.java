package com.mostafa.qa.api;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.mostafa.qa.stub.ApiStubs;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * Contract check: the user payload must keep the shape the clients expect.
 * If a field is renamed, removed or changes type, this test fails before a
 * consumer notices.
 */
@DisplayName("User API contract")
class UserContractTest {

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

    @Test
    @DisplayName("GET /users/1 matches the user schema")
    void userPayloadMatchesSchema() {
        given()
                .accept(ContentType.JSON)
        .when()
                .get("/users/1")
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }
}
