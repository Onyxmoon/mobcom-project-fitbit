package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.bikerun;

import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelStore;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.preference.PreferenceManager;

import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.MainActivity;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingBikerunBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.settings.HeartRateSensorMode;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingDataPoint;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.service.ExerciseService;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.date.TimeFormater;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingControl;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingState;

public class BikeRunFragment extends Fragment implements ServiceConnection {

    private final String TAG = "BikeRunFragment";

    // Services
    public ExerciseService exerciseService;
    SharedPreferences sp;

    // View binding
    private BikeRunViewModel bikeRunViewModel;
    private FragmentTrackingBikerunBinding binding;
    private TrackingControl trackingControl;

    // Scheduler
    private final int UPDATE_INTERVAL = 500;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);

        bikeRunViewModel =
                new ViewModelProvider(requireActivity()).get(BikeRunViewModel.class);

        binding = FragmentTrackingBikerunBinding.inflate(inflater, container, false);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setViewModel(bikeRunViewModel);

        // Tracking control
        trackingControl = new TrackingControl(binding.trackingControl);
        trackingControl.setOnClickListener(this::onTrackingControlClicked);
        bikeRunViewModel.getTrackingState().observe(getViewLifecycleOwner(), trackingState ->
                trackingControl.updateTrackingControlState(trackingState));

        // Bind exercise service
        Intent exerciseServiceIntent = new Intent(requireActivity(), ExerciseService.class);
        exerciseServiceIntent.putExtra("UPDATE_INTERVAL", UPDATE_INTERVAL);
        exerciseServiceIntent.putExtra("TRACKING_TYPE",
                bikeRunViewModel.getTrackingType().getValue());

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

        if (bikeRunViewModel.getTrackingState().getValue() == TrackingState.ACTIVE ||
                bikeRunViewModel.getTrackingState().getValue() == TrackingState.PAUSED) {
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

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.appbar_context_bikerun, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        NavController navController = Navigation.findNavController(requireActivity(),
                R.id.nav_host_fragment_content_main);
        if (item.getItemId() == R.id.action_track) {
            navController.navigate(R.id.action_nav_tracking_bikerun_to_nav_tracking_bikerun_track);
            return true;
        } else if (item.getItemId() == R.id.action_cardio) {
            navController.navigate(R.id.action_nav_tracking_bikerun_to_nav_tracking_bikerun_cardio);
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    private void onTrackingControlClicked(View view) {
        if (view.getId() == R.id.fabMain) {
            switch (Objects.requireNonNull(bikeRunViewModel.getTrackingState().getValue())) {
                case ACTIVE:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to pause");
                    switchTrackingState(TrackingState.PAUSED);
                    break;
                case FINISHED:
                    bikeRunViewModel.resetValues();
                case INITIAL:
                    if (exerciseService != null) exerciseService.reset();
                case PAUSED:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to active");
                    switchTrackingState(TrackingState.ACTIVE);
                    break;
            }
        } else if (view.getId() == R.id.fabFinish) {
            Log.d(TAG, "onTrackingControlClicked: Switch state to finished");
            sp.edit().putInt("tracking_count", sp.getInt("tracking_count", 0) + 1).apply();
            switchTrackingState(TrackingState.FINISHED);
        }
    }

    private void switchTrackingState(TrackingState trackingState) {
        switch (trackingState) {
            case INITIAL:
                break;
            case PAUSED:
                bikeRunViewModel.setTrackingState(TrackingState.PAUSED);
                exerciseService.pause();
                break;
            case FINISHED:
                ((MainActivity) requireActivity()).lockNavigation(false, false);
                bikeRunViewModel.setTrackingState(TrackingState.FINISHED);
                break;
            case ACTIVE:
                ((MainActivity) requireActivity()).lockNavigation(true, true);
                bikeRunViewModel.setTrackingState(TrackingState.ACTIVE);
                exerciseService.start();
                break;
        }
        Log.d(TAG, "switchTrackingState: Switched to state: " + trackingState.name());
    }

    private final ExerciseService.OnNewTrackingPointListener trackingLoop =
            new ExerciseService.OnNewTrackingPointListener() {
                @Override
                public void onNewTrackingPoint(TrackingDataPoint trackingDataPoint) {
                    bikeRunViewModel.getExercise().add(trackingDataPoint);
                    bikeRunViewModel.setTimeOfDay(SimpleDateFormat
                            .getTimeInstance(SimpleDateFormat.MEDIUM, Locale.GERMAN).format(new Date()));
                    float weight = Float.parseFloat(sp
                            .getString("preferences_profile_weight", "65"));
                    bikeRunViewModel
                            .setCalories((int) (bikeRunViewModel
                                    .getExercise().getCurrentDistance() / 1000 * weight * 0.9));

                    if (sp.getBoolean("preference_heartrate_switch_main", false)) {
                        bikeRunViewModel
                                .setHeartRate(trackingDataPoint.getBpm());
                        bikeRunViewModel
                                .setHeartRateAverage(bikeRunViewModel.getExercise().getAverageBPM());
                    }
                    bikeRunViewModel.setDistance(bikeRunViewModel.getExercise()
                            .getCurrentDistance() / 1000);
                    bikeRunViewModel
                            .setAverageSpeed((int)(bikeRunViewModel.getExercise().getAverageSpeed() * 3.6f));
                    bikeRunViewModel.setSpeed((int) trackingDataPoint.getLocation().getSpeed());
                    bikeRunViewModel
                            .setSpeed((int) (trackingDataPoint.getLocation().getSpeed() * 3.6f));
                    Log.d(TAG, "trackingLoop: Entries " + bikeRunViewModel.getExercise().size());
                }
            };

    private final ExerciseService.OnReadyToTrackListener readyToTrackListener
            = new ExerciseService.OnReadyToTrackListener() {
        @Override
        public void onReadyToTrack() {
            binding.trackingControl.fabMain.setEnabled(true);
        }
    };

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
            bikeRunViewModel.setExercise(exerciseService.getExercise());
        }
        exerciseService.addServiceReadyToTrackListener(readyToTrackListener);
        exerciseService.addOnNewTrackingPointListener(trackingLoop);
        Log.d(TAG, "onServiceConnected: Service connected");
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {

    }
}