package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.cardio;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;

public class CardioViewModel extends TrackingViewModel {

    public CardioViewModel() {
        super(TrackingType.CARDIO);
    }

}