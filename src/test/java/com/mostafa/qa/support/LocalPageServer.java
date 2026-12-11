package com.mostafa.qa.support;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;

/**
 * Serves a page from {@code src/test/resources/web} on a free local port, so the
 * Selenium tests never depend on a live website.
 */
public final class LocalPageServer implements AutoCloseable {

    private final HttpServer server;

    private LocalPageServer(HttpServer server) {
        this.server = server;
    }

    /** Serves {@code /web/<page>} at {@code /<page>}, for example "login.html". */
    public static LocalPageServer serving(String page) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/" + page, exchange -> {
            byte[] body = readResource("/web/" + page);
            if (body == null) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        return new LocalPageServer(server);
    }

    public String urlFor(String page) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/" + page;
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private static byte[] readResource(String path) {
        try (InputStream in = LocalPageServer.class.getResourceAsStream(path)) {
            return in == null ? null : in.readAllBytes();
        } catch (IOException e) {
            return null;
        }
    }
}
