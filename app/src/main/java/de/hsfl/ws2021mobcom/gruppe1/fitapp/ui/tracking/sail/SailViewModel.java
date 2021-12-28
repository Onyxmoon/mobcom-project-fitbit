package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Locale;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;

public class SailViewModel extends TrackingViewModel {
    private final MutableLiveData<String> timeOfDay;
    private final MutableLiveData<String> duration;
    private final MutableLiveData<Integer> course;
    private final MutableLiveData<Integer> averageCourse;
    private final MutableLiveData<String> distance;
    private final MutableLiveData<Double> latitude;
    private final MutableLiveData<Double> longitude;

    public SailViewModel() {
        super(TrackingType.SAIL);
        timeOfDay = new MutableLiveData<>("-");
        duration = new MutableLiveData<>("00:00:00");
        course = new MutableLiveData<>(0);
        averageCourse = new MutableLiveData<>(0);
        distance = new MutableLiveData<>("0.0");
        latitude = new MutableLiveData<>(0.0);
        longitude = new MutableLiveData<>(0.0);
    }

    @Override
    public void resetValues() {
        super.resetValues();
        timeOfDay.setValue("-");
        duration.setValue("00:00:00");
        course.setValue(0);
        averageCourse.setValue(0);
        distance.setValue("0.0");
    }

    public LiveData<String> getTimeOfDay() {
        return timeOfDay;
    }

    public LiveData<String> getDuration() {
        return duration;
    }

    public LiveData<Integer> getCourse() {
        return course;
    }

    public LiveData<Integer> getAverageCourse() {
        return averageCourse;
    }

    public LiveData<String> getDistance() {
        return distance;
    }

    public LiveData<Double> getLatitude() {
        return latitude;
    }

    public LiveData<Double> getLongitude() {
        return longitude;
    }

    public void setCourse(int course) {
        int smooth = (int) (this.course.getValue() + 0.5f * (course - this.course.getValue()));
        this.course.postValue(smooth);
    }

    public void setTimeOfDay(String time) {
        this.timeOfDay.postValue(time);
    }

    public void setDuration(String duration) {
        this.duration.postValue(duration);
    }

    public void setAverageCourse(int averageCourse) {
        this.averageCourse.postValue(averageCourse);
    }

    public void setDistance(float distance) {
        this.distance.postValue(String.format(Locale.ENGLISH, "%1.1f", distance));
    }

    public void setLatitude(double latitude) {
        this.latitude.postValue(latitude);
    }

    public void setLongitude(double longitude) {
        this.longitude.postValue(longitude);
    }
}