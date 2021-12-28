package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sup;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Locale;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;

public class StandUpPaddlingViewModel extends TrackingViewModel {

    private final MutableLiveData<String> timeOfDay;
    private final MutableLiveData<String> duration;
    private MutableLiveData<String> distance;

    public StandUpPaddlingViewModel() {
        super(TrackingType.SUP);
        timeOfDay = new MutableLiveData<>("-");
        duration = new MutableLiveData<>("00:00:00");
        distance = new MutableLiveData<>("0.0");
    }

    @Override
    public void resetValues() {
        super.resetValues();
        timeOfDay.setValue("-");
        duration.setValue("00:00:00");
        distance.setValue("0.0");
    }

    public LiveData<String> getTimeOfDay() {
        return timeOfDay;
    }

    public LiveData<String> getDuration() {
        return duration;
    }

    public LiveData<String> getDistance() {
        return distance;
    }

    public void setTimeOfDay(String time) {
        this.timeOfDay.postValue(time);
    }

    public void setDuration(String duration) {
        this.duration.postValue(duration);
    }

    public void setDistance(float distance) {
        this.distance.postValue(String.format(Locale.ENGLISH, "%1.1f", distance));
    }
}