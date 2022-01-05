package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.bikerun;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.Locale;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;

public class BikeRunViewModel extends TrackingViewModel {

    private final MutableLiveData<Integer> calories;
    private final MutableLiveData<String> distance;
    private final MutableLiveData<String> averageSpeed;

    public BikeRunViewModel() {
        super(TrackingType.BIKERUN);
        calories = new MutableLiveData<>(0);
        distance = new MutableLiveData<>("0.0");
        averageSpeed = new MutableLiveData<>("0");
    }

    @Override
    public void resetValues() {
        super.resetValues();
        calories.setValue(0);
        distance.setValue("0.0");
        averageSpeed.setValue("0");
    }

    public LiveData<Integer> getCalories() {
        return calories;
    }

    public LiveData<String> getAverageSpeed() {
        return averageSpeed;
    }

    public LiveData<String> getDistance() {
        return distance;
    }

    public void setCalories(int calories) {
        this.calories.postValue(calories);
    }

    public void setAverageSpeed(int averageSpeed) {
        this.averageSpeed.postValue(String.valueOf(averageSpeed));
    }

    public void setDistance(float distance) {
        this.distance.postValue(String.format(Locale.ENGLISH, "%1.1f", distance));
    }

}