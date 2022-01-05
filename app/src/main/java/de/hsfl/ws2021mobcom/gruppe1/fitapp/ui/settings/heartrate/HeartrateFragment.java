package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.settings.heartrate;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.transition.TransitionManager;

import com.google.android.material.button.MaterialButtonToggleGroup;

import de.hsfl.tjwa.blheartrateconnection.HeartSensorController;
import de.hsfl.tjwa.blheartrateconnection.procedure.OnBluetoothListener;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.MainActivity;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentSettingsHeartrateBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingCardioBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.settings.HeartRateSensorMode;

public class HeartrateFragment extends Fragment {

    private HeartrateViewModel heartrateViewModel;
    private SharedPreferences sharedPreferences;
    private FragmentSettingsHeartrateBinding binding;

    HeartSensorController heartSensorController;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        heartrateViewModel =
                new ViewModelProvider(this).get(HeartrateViewModel.class);

        // Get shared default preferences
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireContext());
        // Initialize preferences
        initializePreferences();
        // Update view model on start with preferences
        hydrateViewModel();

        // Inflate binding and set view model
        binding = FragmentSettingsHeartrateBinding.inflate(inflater, container, false);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setViewModel(heartrateViewModel);


        // Set listener and observer
        heartrateViewModel.getTrackingEnabled().observe(getViewLifecycleOwner()
                , this::onMainSwitchToggled);
        binding.settingsHeartrateSourceButton.addOnButtonCheckedListener(this::onSourceChanged);
        binding.settingsHeartrateConnectionTestButton.setOnClickListener(this::onTestConnectionClicked);

        // Initialize heart sensor controller
        heartSensorController = new HeartSensorController((AppCompatActivity)this.getContext());

        return binding.getRoot();
    }

    private void initializePreferences() {
        if (!sharedPreferences.contains("preference_heartrate_switch_main")) {
            sharedPreferences.edit()
                    .putBoolean ("preference_heartrate_switch_main", false)
                    .apply();
        }

        if (!sharedPreferences.contains("preference_heartrate_source")) {
            sharedPreferences.edit()
                    .putString("preference_heartrate_source",
                            HeartRateSensorMode.SIMULATED.toString())
                    .apply();
        }
    }

    private void hydrateViewModel() {
        heartrateViewModel.getTrackingEnabled()
                .setValue(sharedPreferences
                        .getBoolean("preference_heartrate_switch_main", false));

        heartrateViewModel.setHeartRateSensorMode(HeartRateSensorMode.valueOf(sharedPreferences
                .getString("preference_heartrate_source", "SIMULATED" )));
    }

    private void onMainSwitchToggled(boolean b) {
        sharedPreferences.edit()
                .putBoolean ("preference_heartrate_switch_main", b)
                .apply();
    }

    private void onSourceChanged(MaterialButtonToggleGroup group, int checkedId, boolean isChecked) {
        heartrateViewModel.getHeartRateSensorModeLD().setValue(checkedId);
        if (checkedId == R.id.settings_heartrate_source_button_simulated) {
            sharedPreferences.edit()
                    .putString("preference_heartrate_source",
                            HeartRateSensorMode.SIMULATED.toString())
                    .apply();
        } else if (checkedId == R.id.settings_heartrate_source_button_bluetooth) {
            sharedPreferences.edit()
                    .putString("preference_heartrate_source",
                            HeartRateSensorMode.BLUETOOTH.toString())
                    .apply();
        }
    }

    private void onTestConnectionClicked(View view) {
        binding.settingsHeartrateConnectionTestButton.setText("");
        binding.settingsHeartrateConnectionTestProgress.setVisibility(View.VISIBLE);

        switch (HeartrateViewModel.getHeartRateSensorMode()) {
            case SIMULATED:
                heartSensorController.startSimulation(1000);
                if (heartSensorController.isSimulating()) {
                    TransitionManager.beginDelayedTransition(binding.settingsHeartrateScrollview);
                    binding.settingsHeartrateConnectionTestButton.setText("Connection established");
                    binding.settingsHeartrateConnectionTestProgress.setVisibility(View.GONE);
                } else {
                    TransitionManager.beginDelayedTransition(binding.settingsHeartrateScrollview);
                    binding.settingsHeartrateConnectionTestButton.setText("Connection failure");
                    binding.settingsHeartrateConnectionTestProgress.setVisibility(View.GONE);
                }
                heartSensorController.stopAll();
                break;
            case BLUETOOTH:
                heartSensorController.startBluetooth(false);
                break;
        }
    }



    @Override
    public void onDestroyView() {
        binding = null;
        heartSensorController.stopAll();
        heartSensorController = null;
        super.onDestroyView();
    }

}