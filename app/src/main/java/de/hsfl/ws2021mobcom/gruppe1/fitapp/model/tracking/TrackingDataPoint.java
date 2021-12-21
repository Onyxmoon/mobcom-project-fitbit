package de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking;

import android.location.Location;

public class TrackingDataPoint {

    private final long elapsedTime;
    private final Location location;
    private int bpm;

    public TrackingDataPoint(long elapsedTime, Location location, int bpm) {
        this.elapsedTime = elapsedTime;
        this.location = location;
        this.bpm = bpm;
    }

    public TrackingDataPoint(long elapsedTime, Location location) {
        this.elapsedTime = elapsedTime;
        this.location = location;
    }

    public long getElapsedTime() {
        return elapsedTime;
    }

    public Location getLocation() {
        return location;
    }

    public int getBpm() {
        return bpm;
    }
}
