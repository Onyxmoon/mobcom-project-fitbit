package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class WindsurfViewModel extends ViewModel {
    private MutableLiveData<String> mText;

    public WindsurfViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is wind surf fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}