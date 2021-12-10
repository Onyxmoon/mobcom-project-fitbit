package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SailViewModel extends ViewModel {
    private MutableLiveData<String> mText;

    public SailViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is sail fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}