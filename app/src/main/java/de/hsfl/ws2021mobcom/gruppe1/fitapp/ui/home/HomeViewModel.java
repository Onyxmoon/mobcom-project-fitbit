package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HomeViewModel extends ViewModel {

    private final MutableLiveData<String> greetings;

    private final MutableLiveData<String> exerciseCount;


    public HomeViewModel() {
        greetings = new MutableLiveData<>("Hello!");
        exerciseCount = new MutableLiveData<>("0");
    }

    public LiveData<String> getGreetings() {
        return greetings;
    }

    public LiveData<String> getExerciseCount() {
        return exerciseCount;
    }

    public void setGreetings(String greetings) {
        this.greetings.postValue(greetings);
    }

    public void setExerciseCount(String exerciseCount) {
        this.exerciseCount.postValue(exerciseCount);
    }
}