package com.example.tracking;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;

/**
 * The real-time channel. Any client (driver app OR customer app) connects here
 * via a plain browser WebSocket — no STOMP, no SockJS, just the raw protocol.
 *
 * Whatever text one client sends via send() gets rebroadcast to every other
 * connected client. That's the entire "push location to the map" mechanism.
 */
public class TrackingWebSocketServer extends WebSocketServer {

    public TrackingWebSocketServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("[WS] client connected: " + conn.getRemoteSocketAddress());
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        System.out.println("[WS] client disconnected: " + conn.getRemoteSocketAddress());
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        // A driver's browser/app sent a raw JSON location update — rebroadcast
        // it to everyone else (customer apps tracking this order).
        System.out.println("[WS] received: " + message);
        broadcast(message);
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        System.err.println("[WS] error: " + ex.getMessage());
    }

    @Override
    public void onStart() {
        System.out.println("[WS] WebSocket server started on port " + getPort());
    }
}
