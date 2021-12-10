package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.cardio;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CardioViewModel extends ViewModel {
    private MutableLiveData<String> mText;

    public CardioViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is bike run fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}