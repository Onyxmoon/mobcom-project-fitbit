package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HomeViewModel extends ViewModel {

    private MutableLiveData<String> mGreetings;

    private MutableLiveData<String> mText;


    public HomeViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is home fragment");

        mGreetings = new MutableLiveData<>();
    }

    public LiveData<String> getText() {
        return mText;
    }

    public LiveData<String> getGreetings() {
        return mGreetings;
    }

    public void setGreetings(String greetings) {
        mGreetings.setValue(greetings);
    }
}