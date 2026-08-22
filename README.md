# Real-Time Order Tracking — Basic Java 26 Version (No Frameworks)

A minimal, "from scratch" version of the same real-time order tracking demo —
this time using **plain Java 26** instead of Spring Boot, so you can see the
mechanics with almost nothing hidden by a framework.

Java 26 (GA March 17, 2026) is used here purely as the current JDK version —
this project doesn't rely on any Java-26-specific language feature, it's
written at a basic/beginner level intentionally.

## How it works

```
Driver's phone/browser         WebSocket server (:8887)        Customer's browser
        |                              |                               |
        |  raw WebSocket message       |                               |
        |------------------------------>                               |
        |                              |  broadcast() to all clients   |
        |                              |------------------------------->
        |                              |                               |  marker moves
```

Only two moving parts, both plain Java:

1. **`TrackingWebSocketServer`** — a WebSocket server (using the lightweight
   `Java-WebSocket` library, since the JDK itself only ships a WebSocket
   *client*, not a server). Whatever JSON message one client sends, it
   rebroadcasts to every other connected client. That's the entire real-time
   mechanism — no message broker, no STOMP, no SockJS.
2. **`Main`** — starts that WebSocket server on port `8887`, plus a tiny
   built-in JDK `HttpServer` (`com.sun.net.httpserver`) on port `8080` just to
   serve the two static HTML pages.

Supporting pieces:

- **`LocationUpdate`** — plain POJO for one GPS ping (order id, driver id,
  lat/lng, timestamp), converted to/from JSON with Gson.
- **`DriverSimulator`** — a `ScheduledExecutorService` that fakes a driver
  moving along a sample route every 2 seconds, so the demo works immediately
  without needing a second device.
- **`index.html`** (customer view) — opens a plain browser `WebSocket` to
  `ws://localhost:8887`, and moves a Leaflet map marker every time a message
  arrives.
- **`driver.html`** (driver view) — click anywhere on the map to manually
  send a location over the same WebSocket, exactly like a real driver app
  would.

### Why this is "basic level"

- No Spring, no annotations-as-magic, no auto-configuration.
- Exactly one third-party dependency for the WebSocket server itself
  (`Java-WebSocket`) plus Gson for JSON — everything else is JDK built-ins.
- `Main.java` is a single, linear `main()` method you can read top to bottom.

## Requirements

- **JDK 26** installed (`java -version` should show `26`). Get it from
  https://jdk.java.net/26/ or https://adoptium.net if your vendor has
  published a build yet.
- **Maven** installed (`mvn -version`).

## Run it

```bash
cd order-tracking-basic
mvn compile exec:java
```

Or build a runnable jar first:

```bash
mvn package
java -jar target/order-tracking-basic.jar
```

Then open two browser tabs:

- Customer view: http://localhost:8080/index.html
- Driver view: http://localhost:8080/driver.html

The customer's marker will start moving automatically within ~2 seconds
(driven by `DriverSimulator`). Click around on the driver page to send your
own updates too — they'll show up on the customer map in real time as well.

## To make this production-ready, you'd add:

- One WebSocket "room" per order instead of one global broadcast (currently
  every connected client gets every update).
- Authentication on connect, so a driver can't spoof another driver's order,
  and a customer can only subscribe to their own order's channel.
- Reconnect/backoff logic on both HTML pages for flaky mobile networks.
- Persist the last known location (e.g. in a simple in-memory map keyed by
  `orderId`, or Redis for multi-instance deployments) so a customer who opens
  the page mid-delivery sees the last position immediately instead of waiting.
- Replace `DriverSimulator` with the real driver mobile app sending its own
  GPS coordinates over the WebSocket on an interval.

## Project structure

```
order-tracking-basic/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/example/tracking/
    │   ├── Main.java                    (entry point: starts both servers)
    │   ├── TrackingWebSocketServer.java (real-time broadcast channel)
    │   ├── DriverSimulator.java         (fakes a moving driver)
    │   └── LocationUpdate.java          (plain data class)
    └── resources/
        └── static/
            ├── index.html    (customer tracking view)
            └── driver.html   (driver simulator view)
```
