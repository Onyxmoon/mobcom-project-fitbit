package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.settings.heartrate;

import android.util.Log;

import androidx.databinding.BindingAdapter;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.Objects;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.settings.HeartRateSensorMode;
import kotlin.jvm.JvmStatic;

public class HeartrateViewModel extends ViewModel {
    private final MutableLiveData<Boolean> trackingEnabled;
    private final MutableLiveData<Integer> heartRateSensorMode;
    private static HeartRateSensorMode heartRateSensorModeAbsolute;


    public HeartrateViewModel() {
        trackingEnabled = new MutableLiveData<>(false);
        heartRateSensorMode = new MutableLiveData<>(R.id.settings_heartrate_source_button_simulated);
        heartRateSensorModeAbsolute = HeartRateSensorMode.SIMULATED;
    }

    public MutableLiveData<Boolean> getTrackingEnabled() {
        return trackingEnabled;
    }

    public MutableLiveData<Integer> getHeartRateSensorModeLD() {
        return heartRateSensorMode;
    }

    public void setHeartRateSensorMode(HeartRateSensorMode heartRateSensorMode) {
        switch (heartRateSensorMode) {
            case SIMULATED:
                heartRateSensorModeAbsolute = HeartRateSensorMode.SIMULATED;
                this.heartRateSensorMode.postValue(R.id.settings_heartrate_source_button_simulated);
                break;
            case BLUETOOTH:
                heartRateSensorModeAbsolute = HeartRateSensorMode.BLUETOOTH;
                this.heartRateSensorMode.postValue(R.id.settings_heartrate_source_button_bluetooth);
                break;
        }
    }

    public static HeartRateSensorMode getHeartRateSensorMode() {
        return heartRateSensorModeAbsolute;
    }

    @BindingAdapter("checkedButtonDataBinding")
    public static void setChecked(MaterialButtonToggleGroup toggleGroup, int checkedButton) {
        toggleGroup.check(checkedButton);
        if (checkedButton == R.id.settings_heartrate_source_button_simulated) {
            heartRateSensorModeAbsolute = HeartRateSensorMode.SIMULATED;
         } else {
            heartRateSensorModeAbsolute = HeartRateSensorMode.BLUETOOTH;
        }
    }
}