package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.settings.heartrate;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HeartrateViewModel extends ViewModel {
    private MutableLiveData<String> mText;

    public HeartrateViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is setting heartrate sensor fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}