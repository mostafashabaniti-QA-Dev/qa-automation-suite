package com.mostafa.qa.stub;

import com.github.tomakehurst.wiremock.WireMockServer;

import java.util.concurrent.CountDownLatch;

/**
 * Runs the fixture API on a fixed port so tools outside JUnit (JMeter, curl,
 * Postman) can call it.
 *
 * <pre>mvn -q compile exec:java</pre>
 *
 * <p>Stop it with Ctrl+C. Optional first argument: port (default 8089).</p>
 */
public final class StubServer {

    private StubServer() {
    }

    public static void main(String[] args) throws InterruptedException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : ApiStubs.STANDALONE_PORT;
        WireMockServer server = ApiStubs.start(port);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        System.out.println("Stub API listening on http://localhost:" + port);
        System.out.println("  GET  /api/users/1     -> 200");
        System.out.println("  GET  /api/users/999   -> 404");
        System.out.println("  POST /api/users       -> 201, or 400 when name is empty");
        System.out.println("Press Ctrl+C to stop.");

        new CountDownLatch(1).await();
    }
}
