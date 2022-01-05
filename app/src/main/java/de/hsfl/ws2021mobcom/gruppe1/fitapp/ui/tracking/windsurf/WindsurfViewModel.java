package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import androidx.databinding.BindingAdapter;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Locale;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.service.ExerciseService;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;

public class WindsurfViewModel extends TrackingViewModel {

    private final MutableLiveData<Integer> course;
    private final MutableLiveData<Integer> averageCourse;
    private final MutableLiveData<String> distance;


    public WindsurfViewModel() {
        super(TrackingType.WINDSURF);
        course = new MutableLiveData<>(0);
        averageCourse = new MutableLiveData<>(0);
        distance = new MutableLiveData<>("0.0");
    }

    @Override
    public void resetValues() {
        super.resetValues();
        course.setValue(0);
        averageCourse.setValue(0);
        distance.setValue("0.0");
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

    public void setCourse(int course) {
        int smooth = (int) (this.course.getValue() + 0.5f * (course - this.course.getValue()));
        this.course.postValue(smooth);
    }

    public void setAverageCourse(int averageCourse) {
        this.averageCourse.postValue(averageCourse);
    }

    public void setDistance(float distance) {
        this.distance.postValue(String.format(Locale.ENGLISH, "%1.1f", distance));
    }
}