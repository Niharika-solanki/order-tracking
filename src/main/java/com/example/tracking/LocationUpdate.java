package com.example.tracking;

/**
 * Plain data holder for a single GPS ping from a driver.
 * Serialized to/from JSON with Gson — no framework needed.
 */
public class LocationUpdate {

    private String orderId;
    private String driverId;
    private double lat;
    private double lng;
    private long timestamp;

    public LocationUpdate(String orderId, String driverId, double lat, double lng, long timestamp) {
        this.orderId = orderId;
        this.driverId = driverId;
        this.lat = lat;
        this.lng = lng;
        this.timestamp = timestamp;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getDriverId() {
        return driverId;
    }

    public double getLat() {
        return lat;
    }

    public double getLng() {
        return lng;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
