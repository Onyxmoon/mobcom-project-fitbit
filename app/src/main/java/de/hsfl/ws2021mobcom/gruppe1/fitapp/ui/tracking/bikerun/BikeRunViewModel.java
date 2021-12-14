package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.bikerun;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class BikeRunViewModel extends ViewModel {
    private MutableLiveData<String> mText;

    public BikeRunViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is bike run fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }

    public void setText(String text) {
        mText.setValue(text);
    }
}