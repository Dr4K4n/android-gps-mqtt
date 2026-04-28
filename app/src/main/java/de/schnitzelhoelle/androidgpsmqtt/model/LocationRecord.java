package de.schnitzelhoelle.androidgpsmqtt.model;

import java.util.Date;
import java.util.Objects;

/**
 * Model class representing a GPS location record.
 * TDD: This is the first class - defining the data contract.
 */
public class LocationRecord {

    public enum Status {
        PENDING, SENT, ERROR
    }

    private long id;
    private double latitude;
    private double longitude;
    private float accuracy;
    private Date timestamp;
    private Status status;

    public LocationRecord() {
        this.timestamp = new Date();
        this.status = Status.PENDING;
    }

    public LocationRecord(double latitude, double longitude, float accuracy) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.accuracy = accuracy;
        this.timestamp = new Date();
        this.status = Status.PENDING;
    }

    public LocationRecord(long id, double latitude, double longitude, float accuracy,
                          Date timestamp, Status status) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.accuracy = accuracy;
        this.timestamp = timestamp;
        this.status = status;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public float getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(float accuracy) {
        this.accuracy = accuracy;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    /**
     * Convert record to JSON-like string for MQTT transmission.
     */
    public String toMqttPayload() {
        return String.format(
            "{\"id\":%d,\"lat\":%.6f,\"lng\":%.6f,\"acc\":%.1f,\"ts\":%d,\"status\":\"%s\"}",
            id, latitude, longitude, accuracy, timestamp.getTime(), status.name()
        );
    }

    @Override
    public String toString() {
        return String.format("LocationRecord{id=%d, lat=%.6f, lng=%.6f, acc=%.1f, ts=%s, status=%s}",
            id, latitude, longitude, accuracy, timestamp, status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LocationRecord that = (LocationRecord) o;
        return id == that.id &&
               Double.compare(that.latitude, latitude) == 0 &&
               Double.compare(that.longitude, longitude) == 0 &&
               Float.compare(that.accuracy, accuracy) == 0 &&
               Objects.equals(timestamp, that.timestamp) &&
               status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, latitude, longitude, accuracy, timestamp, status);
    }
}
