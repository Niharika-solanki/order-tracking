package com.example.tracking;

import com.google.gson.Gson;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Fakes a delivery driver's GPS pings every 2 seconds so the demo shows
 * movement immediately, without needing a second real device.
 *
 * In production this class wouldn't exist — the real driver's phone would
 * open a WebSocket connection to TrackingWebSocketServer and send() its own
 * location updates on a timer instead.
 */
public class DriverSimulator {

    private static final Gson GSON = new Gson();

    // Sample route (Pune, India) the driver "drives" in a loop
    private static final List<double[]> ROUTE = List.of(
            new double[]{18.5204, 73.8567},
            new double[]{18.5214, 73.8577},
            new double[]{18.5226, 73.8583},
            new double[]{18.5239, 73.8591},
            new double[]{18.5251, 73.8602},
            new double[]{18.5261, 73.8615},
            new double[]{18.5248, 73.8628},
            new double[]{18.5233, 73.8622},
            new double[]{18.5219, 73.8608},
            new double[]{18.5208, 73.8588}
    );

    private final TrackingWebSocketServer server;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private int index = 0;

    public DriverSimulator(TrackingWebSocketServer server) {
        this.server = server;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::tick, 2, 2, TimeUnit.SECONDS);
    }

    private void tick() {
        double[] point = ROUTE.get(index % ROUTE.size());
        LocationUpdate update = new LocationUpdate(
                "ORDER123",
                "DRIVER007",
                point[0],
                point[1],
                System.currentTimeMillis()
        );
        server.broadcast(GSON.toJson(update));
        index++;
    }

    public void stop() {
        scheduler.shutdownNow();
    }
}
