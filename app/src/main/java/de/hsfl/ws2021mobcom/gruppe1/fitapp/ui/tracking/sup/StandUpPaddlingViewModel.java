package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sup;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class StandUpPaddlingViewModel extends ViewModel {
    private MutableLiveData<String> mText;

    public StandUpPaddlingViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is stand up paddling fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}