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
    private MutableLiveData<String> speed;

    private Exercise excercise;

    public TrackingViewModel(TrackingType trackingType){
        this.trackingState = new MutableLiveData<>(TrackingState.INITIAL);
        this.trackingType = new MutableLiveData<>(trackingType);
        this.excercise = new Exercise(trackingType);
        this.speed = new MutableLiveData<>("0");
    }

    public void resetValues() {
        this.excercise = new Exercise(trackingType.getValue());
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
        return excercise;
    }

    public void setExercise(Exercise exercise) {
        this.excercise = exercise;
    }

    public LiveData<String> getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed.postValue(String.valueOf(speed));
    }
}
