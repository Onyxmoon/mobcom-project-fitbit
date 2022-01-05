package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.Exercise;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingState;

public abstract class TrackingViewModel extends ViewModel {

    private final MutableLiveData<TrackingState> trackingState;
    private final MutableLiveData<TrackingType> trackingType;
    private final MutableLiveData<String> timeOfDay;
    private final MutableLiveData<String> duration;
    private final MutableLiveData<Integer> calories;
    private final MutableLiveData<Integer> heartRate;
    private final MutableLiveData<Integer> heartRateAverage;
    private MutableLiveData<String> speed;

    private Exercise exercise;

    public TrackingViewModel(TrackingType trackingType){
        this.trackingState = new MutableLiveData<>(TrackingState.INITIAL);
        this.trackingType = new MutableLiveData<>(trackingType);
        this.exercise = new Exercise(trackingType);
        timeOfDay = new MutableLiveData<>("--:--:--");
        duration = new MutableLiveData<>("00:00:00");
        calories = new MutableLiveData<>(0);
        heartRate = new MutableLiveData<>(0);
        heartRateAverage = new MutableLiveData<>(0);
        this.speed = new MutableLiveData<>("0");
    }

    public void resetValues() {
        this.exercise = new Exercise(trackingType.getValue());
        this.speed.setValue("0");
    }


    public final LiveData<TrackingState> getTrackingState() {
        return this.trackingState;
    }

    public final void setTrackingState(TrackingState trackingState) {
        this.trackingState.setValue(trackingState);
    }

    public LiveData<TrackingType> getTrackingType() {
        return trackingType;
    }

    public Exercise getExercise() {
        return exercise;
    }

    public void setExercise(Exercise exercise) {
        this.exercise = exercise;
    }

    public LiveData<String> getTimeOfDay() {
        return timeOfDay;
    }

    public LiveData<String> getDuration() {
        return duration;
    }

    public LiveData<Integer> getCalories() {
        return calories;
    }

    public LiveData<Integer> getHeartRate() {
        return heartRate;
    }

    public LiveData<Integer> getHeartRateAverage() {
        return heartRateAverage;
    }

    public LiveData<String> getSpeed() {
        return speed;
    }

    public void setTimeOfDay(String time) {
        this.timeOfDay.postValue(time);
    }

    public void setDuration(String duration) {
        this.duration.postValue(duration);
    }

    public void setCalories(int calories) {
        this.calories.postValue(calories);
    }

    public void setHeartRate(int heartRate) {
        this.heartRate.postValue(heartRate);
    }

    public void setHeartRateAverage(int heartRateAverage) {
        this.heartRateAverage.postValue(heartRateAverage);
    }

    public void setSpeed(int speed) {
        this.speed.postValue(String.valueOf(speed));
    }
}
