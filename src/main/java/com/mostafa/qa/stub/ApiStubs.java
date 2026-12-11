package com.mostafa.qa.stub;

import com.github.tomakehurst.wiremock.WireMockServer;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

/**
 * The fixture API used by both the RestAssured suite and the JMeter plan.
 *
 * <p>It stands in for a small user service so the tests never depend on a public
 * API: same requests, same status codes, same payloads, no network needed.</p>
 */
public final class ApiStubs {

    /** Fixed port used when the stub is started as a standalone server for JMeter. */
    public static final int STANDALONE_PORT = 8089;

    public static final String USER_JSON =
            "{\"id\":1,\"name\":\"Ada Lovelace\",\"email\":\"ada@example.test\",\"role\":\"admin\",\"active\":true}";

    public static final String CREATED_USER_JSON =
            "{\"id\":42,\"name\":\"Grace Hopper\",\"email\":\"grace@example.test\",\"role\":\"developer\",\"active\":true}";

    private ApiStubs() {
    }

    /** Starts a stub on a free port. */
    public static WireMockServer startOnFreePort() {
        return start(0);
    }

    /** Starts a stub on the given port (0 picks a free one) and registers the default stubs. */
    public static WireMockServer start(int port) {
        WireMockServer server = new WireMockServer(options().port(port));
        server.start();
        registerDefaults(server);
        return server;
    }

    /** Registers (or re-registers) the default stubs on an already running server. */
    public static void registerDefaults(WireMockServer server) {
        // GET /api/users/1 - happy path
        server.stubFor(get(urlEqualTo("/api/users/1"))
                .atPriority(10)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(USER_JSON)));

        // GET /api/users/999 - unknown user
        server.stubFor(get(urlEqualTo("/api/users/999"))
                .atPriority(10)
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\":\"USER_NOT_FOUND\",\"message\":\"No user with id 999\"}")));

        // POST /api/users with a blank name - validation error (higher priority than the success stub)
        server.stubFor(post(urlEqualTo("/api/users"))
                .atPriority(1)
                .withRequestBody(matchingJsonPath("$.name", equalTo("")))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\":\"VALIDATION_ERROR\",\"fields\":{\"name\":\"must not be blank\"}}")));

        // POST /api/users - created
        server.stubFor(post(urlEqualTo("/api/users"))
                .atPriority(10)
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withHeader("Location", "/api/users/42")
                        .withBody(CREATED_USER_JSON)));
    }
}
