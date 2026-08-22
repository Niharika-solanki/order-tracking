package com.example.tracking;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;

/**
 * Entry point. Starts two plain servers, no framework involved:
 *
 *   1. An HTTP server (built into the JDK — com.sun.net.httpserver) on :8080
 *      that just serves the static HTML/JS files.
 *   2. A WebSocket server on :8887 (TrackingWebSocketServer) that pushes
 *      location updates in real time.
 *
 * Plus a DriverSimulator that fakes a moving driver so the demo works
 * immediately with no second device needed.
 */
public class Main {

    private static final int HTTP_PORT = 8080;
    private static final int WS_PORT = 8887;

    public static void main(String[] args) throws IOException {
        // --- 1. Static file server (serves index.html / driver.html) ---
        HttpServer httpServer = HttpServer.create(new InetSocketAddress(HTTP_PORT), 0);
        httpServer.createContext("/", Main::serveStaticFile);
        httpServer.setExecutor(null);
        httpServer.start();
        System.out.println("[HTTP] serving static files on http://localhost:" + HTTP_PORT);

        // --- 2. WebSocket server (real-time channel) ---
        TrackingWebSocketServer wsServer = new TrackingWebSocketServer(WS_PORT);
        wsServer.start();

        // --- 3. Simulated driver, broadcasting fake GPS pings every 2s ---
        DriverSimulator simulator = new DriverSimulator(wsServer);
        simulator.start();

        System.out.println();
        System.out.println("Open http://localhost:" + HTTP_PORT + "/index.html  (customer tracking view)");
        System.out.println("Open http://localhost:" + HTTP_PORT + "/driver.html (driver simulator view)");
    }

    private static void serveStaticFile(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }

        String resourcePath = "/static" + path;
        InputStream in = Main.class.getResourceAsStream(resourcePath);

        if (in == null) {
            String notFound = "404 Not Found: " + path;
            exchange.sendResponseHeaders(404, notFound.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound.getBytes());
            }
            return;
        }

        exchange.getResponseHeaders().set("Content-Type", contentTypeFor(path));
        byte[] bytes = in.readAllBytes();
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
        in.close();
    }

    private static String contentTypeFor(String path) {
        if (path.endsWith(".html")) return "text/html; charset=utf-8";
        if (path.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (path.endsWith(".css")) return "text/css; charset=utf-8";
        return "application/octet-stream";
    }
}
