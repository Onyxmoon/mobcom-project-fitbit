package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.databinding.BindingAdapter;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;

public class WindsurfViewModel extends TrackingViewModel {
    private MutableLiveData<String> timeOfDay;
    private MutableLiveData<String> duration;
    private MutableLiveData<Integer> course;
    private MutableLiveData<Integer> averageCourse;
    private MutableLiveData<String> distance;
    private MutableLiveData<String> speed;


    public WindsurfViewModel() {
        super(TrackingType.WINDSURF);
        timeOfDay = new MutableLiveData<>("00:00:00");
        duration = new MutableLiveData<>("00:00:00");
        course = new MutableLiveData<>(0);
        averageCourse = new MutableLiveData<>(0);
        distance = new MutableLiveData<>("0.0");
        speed = new MutableLiveData<>("0");
    }

    public LiveData<String> getTimeOfDay() {
        return timeOfDay;
    }

    public LiveData<String> getDuration() {
        return duration;
    }

    public LiveData<Integer> getCourse() {
        return course;
    }

    public LiveData<Integer> getAverageCourse() {
        return averageCourse;
    }

    public LiveData<String> getDistance() {
        return distance;
    }

    public LiveData<String> getSpeed() {
        return speed;
    }

    public void setCourse(int course) {
        this.course.postValue(course);
    }
}