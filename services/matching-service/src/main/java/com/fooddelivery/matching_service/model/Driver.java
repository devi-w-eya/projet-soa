package com.fooddelivery.matching_service.model;


public class Driver {
    private final String driverId;
    private double latitude;
    private double longitude;
    private boolean available;

    public Driver(String driverId, double latitude, double longitude, boolean available) {
        this.driverId = driverId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.available = available;
    }

    public String getDriverId() { return driverId; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isAvailable() { return available; }

    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setAvailable(boolean available) { this.available = available; }
}