package de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking;

import android.os.Build;

import com.google.common.primitives.Doubles;
import com.google.common.primitives.Floats;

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

    /**
     * Gets the total distance in meters
     * @return distance in meters
     */
    public float getCurrentDistance() {
        float distance = 0;
        for (int i = 0; i < this.size() - 2; i++) {
            distance += this.get(i).getLocation().distanceTo(this.get(i+1).getLocation());
        }
        return distance;
    }

    public float getAverageSpeed() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return stream()
                    .map(current -> current.getLocation().getSpeed())
                    .reduce(0f, Float::sum) / this.size();
        } else {
            float average = 0;
            for (int i = 0; i < this.size(); i++) {
                average += this.get(i).getLocation().getSpeed();
            }
            average /= this.size();
            return average;
        }
    }

    public float getAverageCourse() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return stream()
                    .map(current -> current.getLocation().getBearing())
                    .reduce(0f, Float::sum) / this.size();
        } else {
            float average = 0;
            for (int i = 0; i < this.size(); i++) {
                average += this.get(i).getLocation().getBearing();
            }
            average /= this.size();
            return average;
        }
    }

    public int getAverageBPM() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return stream()
                    .map(TrackingDataPoint::getBpm)
                    .reduce(0, Integer::sum) / this.size();
        } else {
            int average = 0;
            for (int i = 0; i < this.size(); i++) {
                average += this.get(i).getBpm();
            }
            average /= this.size();
            return average;
        }
    }

    public float[] getFloatDataSetBPM() {
        if (size() <= 200) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                return Floats.toArray(Doubles.
                        asList(this.stream().mapToDouble(TrackingDataPoint::getBpm).toArray()));
            } else {
                float[] floatArray = new float[this.size()];
                for (int i = 0 ; i < this.size(); i++) {
                    floatArray[i] = (float) this.get(i).getBpm();
                }
                return floatArray;
            }
        } else {
            float[] floatArray = new float[200];
            for (int i = this.size() - 200 ; i < this.size(); i++) {
                floatArray[i - this.size() + 200] = (float) this.get(i).getBpm();
            }
            return floatArray;
        }
    }
}
