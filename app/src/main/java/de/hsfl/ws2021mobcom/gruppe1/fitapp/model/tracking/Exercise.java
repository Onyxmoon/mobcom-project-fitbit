package de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking;

import android.os.Build;

import java.util.ArrayList;
import java.util.stream.Stream;

public class Exercise extends ArrayList<TrackingDataPoint> {
    TrackingType trackingType;

    public Exercise(TrackingType trackingType) {
        super();
        this.trackingType = trackingType;
    }

    public TrackingType getTrackingType() {
        return trackingType;
    }

    /**
     * Gets the current speed of the locomotion in this exercise
     * @return speed in m/s
     */
    public float getCurrentSpeed() {
        TrackingDataPoint current = this.get(this.size() - 1);
        if (current.getLocation().hasSpeed()) {
            return current.getLocation().getSpeed();
        }
        else if (this.size() >= 2) {
            TrackingDataPoint previous = this.get(this.size() - 2);
            long elapsedTimeInSeconds =
                    (current.getElapsedTime() - previous.getElapsedTime()) / 1000;
            float distanceInMeters = previous.getLocation().distanceTo(current.getLocation());
            // Speed in m/s
            return distanceInMeters / elapsedTimeInSeconds;
        } else {
            return 0;
        }
    }
}
