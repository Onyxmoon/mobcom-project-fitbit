package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sup;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Locale;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;

public class StandUpPaddlingViewModel extends TrackingViewModel {

    private MutableLiveData<String> distance;

    public StandUpPaddlingViewModel() {
        super(TrackingType.SUP);
        distance = new MutableLiveData<>("0.0");
    }

    @Override
    public void resetValues() {
        super.resetValues();
        distance.setValue("0.0");
    }


    public LiveData<String> getDistance() {
        return distance;
    }

    public void setDistance(float distance) {
        this.distance.postValue(String.format(Locale.ENGLISH, "%1.1f", distance));
    }
}