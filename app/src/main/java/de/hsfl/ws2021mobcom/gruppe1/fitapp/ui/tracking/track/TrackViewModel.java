package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.track;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import org.osmdroid.util.GeoPoint;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;

public class TrackViewModel extends TrackingViewModel {

    private MutableLiveData<String> speed;

    public TrackViewModel() {
        super(TrackingType.TRACK);
        speed = new MutableLiveData<>("0");
    }

    public LiveData<String> getSpeed() {
        return speed;
    }

    public void updateSpeed(String speed) {
        this.speed.postValue(speed);
    }
}