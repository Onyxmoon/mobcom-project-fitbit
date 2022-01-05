package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.cardio;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.MainActivity;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingCardioBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.settings.HeartRateSensorMode;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingDataPoint;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.service.ExerciseService;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.date.TimeFormater;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingControl;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingState;

public class CardioFragment extends Fragment implements ServiceConnection {

    private final String TAG = "CardioFragment";

    // Services
    public ExerciseService exerciseService;
    SharedPreferences sp;

    private CardioViewModel cardioViewModel;
    private FragmentTrackingCardioBinding binding;
    private TrackingControl trackingControl;

    // Scheduler
    private final int UPDATE_INTERVAL = 500;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        cardioViewModel =
                new ViewModelProvider(this).get(CardioViewModel.class);

        binding = FragmentTrackingCardioBinding.inflate(inflater, container, false);
        binding.setViewModel(cardioViewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());

        // Tracking control
        trackingControl = new TrackingControl(binding.trackingControl);
        trackingControl.setOnClickListener(this::onTrackingControlClicked);
        cardioViewModel.getTrackingState().observe(getViewLifecycleOwner(), trackingState ->
                trackingControl.updateTrackingControlState(trackingState));

        // Bind exercise service
        Intent exerciseServiceIntent = new Intent(requireActivity(), ExerciseService.class);
        exerciseServiceIntent.putExtra("UPDATE_INTERVAL", UPDATE_INTERVAL);
        exerciseServiceIntent.putExtra("TRACKING_TYPE",
                cardioViewModel.getTrackingType().getValue());

        requireActivity().bindService(exerciseServiceIntent, this, Context.BIND_AUTO_CREATE);
        sp = PreferenceManager.getDefaultSharedPreferences(requireContext());

        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (exerciseService != null && exerciseService.isServiceReadyToTrack()) {
            binding.trackingControl.fabMain.setEnabled(true);
        }

        if (cardioViewModel.getTrackingState().getValue() == TrackingState.ACTIVE ||
                cardioViewModel.getTrackingState().getValue() == TrackingState.PAUSED) {
            ((MainActivity) requireActivity()).lockNavigation(true, true);
        }
    }

    @Override
    public void onDestroyView() {
        binding = null;
        exerciseService.removeOnNewTrackingPointListener(trackingLoop);
        exerciseService.removeServiceReadyToTrackListener(readyToTrackListener);
        requireActivity().unbindService(this);
        super.onDestroyView();
    }

    private final ExerciseService.OnNewTrackingPointListener trackingLoop =
            new ExerciseService.OnNewTrackingPointListener() {
                @Override
                public void onNewTrackingPoint(TrackingDataPoint trackingDataPoint) {
                    cardioViewModel.getExercise().add(trackingDataPoint);

                    cardioViewModel.setTimeOfDay(SimpleDateFormat
                            .getTimeInstance(SimpleDateFormat.MEDIUM, Locale.GERMAN).format(new Date()));
                    cardioViewModel.setDuration(
                            TimeFormater.EpochMilliToMilitaryTime(trackingDataPoint.getElapsedTime()));
                    float weight = Float.parseFloat(sp
                            .getString("preferences_profile_weight", "65"));
                    cardioViewModel
                            .setCalories((int) (cardioViewModel
                                    .getExercise().getCurrentDistance() / 1000 * weight * 0.9));

                    if (sp.getBoolean("preference_heartrate_switch_main", false)) {
                        cardioViewModel
                                .setHeartRate(trackingDataPoint.getBpm());
                        cardioViewModel
                                .setHeartRateAverage(cardioViewModel.getExercise().getAverageBPM());
                        binding.cardioGram.setData(cardioViewModel.getExercise().getFloatDataSetBPM());
                    }

                    Log.d(TAG, "trackingLoop: Entries " + cardioViewModel.getExercise().size());
                }
            };

    private final ExerciseService.OnReadyToTrackListener readyToTrackListener
            = new ExerciseService.OnReadyToTrackListener() {
        @Override
        public void onReadyToTrack() {
            binding.trackingControl.fabMain.setEnabled(true);
        }
    };

    private void onTrackingControlClicked(View view) {
        if (view.getId() == R.id.fabMain) {
            switch (Objects.requireNonNull(cardioViewModel.getTrackingState().getValue())) {
                case ACTIVE:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to pause");
                    switchTrackingState(TrackingState.PAUSED);
                    break;
                case FINISHED:
                case INITIAL:
                    cardioViewModel.resetValues();
                    if (exerciseService != null) exerciseService.reset();
                case PAUSED:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to active");
                    switchTrackingState(TrackingState.ACTIVE);
                    break;
            }
        } else if (view.getId() == R.id.fabFinish) {
            Log.d(TAG, "onTrackingControlClicked: Switch state to finished");
            sp.edit().putInt("tracking_count", sp.getInt("tracking_count", 0)).apply();
            switchTrackingState(TrackingState.FINISHED);
        }
    }

    private void switchTrackingState(TrackingState trackingState) {
        switch (trackingState) {
            case INITIAL:
                break;
            case PAUSED:
                cardioViewModel.setTrackingState(TrackingState.PAUSED);
                exerciseService.pause();
                break;
            case FINISHED:
                ((MainActivity) requireActivity()).lockNavigation(false, false);
                cardioViewModel.setTrackingState(TrackingState.FINISHED);
                break;
            case ACTIVE:
                ((MainActivity) requireActivity()).lockNavigation(true, true);
                cardioViewModel.setTrackingState(TrackingState.ACTIVE);
                exerciseService.start();
                break;
        }
        Log.d(TAG, "switchTrackingState: Switched to state: " + trackingState.name());
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        ExerciseService.ExerciseBinder binder = (ExerciseService.ExerciseBinder) iBinder;
        exerciseService = binder.getService();
        if (sp.getBoolean("preference_heartrate_switch_main", false)) {
            HeartRateSensorMode mode =
                    HeartRateSensorMode.valueOf(sp
                            .getString("preference_heartrate_source", "SIMULATED"));
            exerciseService.trackHeartbeat(true, mode, requireActivity());
        } else {
            binding.cardHeartrate.setAlpha(0.5f);
        }
        if(exerciseService.isExerciseRunning()) {
            cardioViewModel.setExercise(exerciseService.getExercise());
        }
        exerciseService.addServiceReadyToTrackListener(readyToTrackListener);
        exerciseService.addOnNewTrackingPointListener(trackingLoop);
        Log.d(TAG, "onServiceConnected: Service connected");
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {

    }
}