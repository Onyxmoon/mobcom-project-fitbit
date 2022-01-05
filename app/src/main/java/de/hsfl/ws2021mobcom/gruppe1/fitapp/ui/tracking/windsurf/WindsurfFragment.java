package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.IBinder;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.preference.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.MainActivity;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingWindsurfBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingDataPoint;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.service.ExerciseService;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.date.TimeFormater;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingControl;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingState;

public class WindsurfFragment extends Fragment implements ServiceConnection {

    private final String TAG = "WindsurfFragment";

    // Services
    public ExerciseService exerciseService;
    SharedPreferences sp;

    // View bindings
    private WindsurfViewModel windsurfViewModel;
    private FragmentTrackingWindsurfBinding binding;
    private TrackingControl trackingControl;

    // Scheduler
    private final int UPDATE_INTERVAL = 500;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);

        windsurfViewModel =
                new ViewModelProvider(requireActivity()).get(WindsurfViewModel.class);

        binding = FragmentTrackingWindsurfBinding.inflate(inflater, container, false);
        binding.setViewModel(windsurfViewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());

        // Tracking control
        trackingControl = new TrackingControl(binding.trackingControl);
        trackingControl.setOnClickListener(this::onTrackingControlClicked);
        windsurfViewModel.getTrackingState().observe(getViewLifecycleOwner(), trackingState ->
                trackingControl.updateTrackingControlState(trackingState));

        // Bind exercise service
        Intent exerciseServiceIntent = new Intent(requireActivity(), ExerciseService.class);
        exerciseServiceIntent.putExtra("UPDATE_INTERVAL", UPDATE_INTERVAL);
        exerciseServiceIntent.putExtra("TRACKING_TYPE",
                windsurfViewModel.getTrackingType().getValue());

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

        if (windsurfViewModel.getTrackingState().getValue() == TrackingState.ACTIVE
                || windsurfViewModel.getTrackingState().getValue() == TrackingState.PAUSED) {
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
            windsurfViewModel.getExercise().add(trackingDataPoint);

            windsurfViewModel.setTimeOfDay(SimpleDateFormat
                    .getTimeInstance(SimpleDateFormat.MEDIUM, Locale.GERMAN).format(new Date()));
            windsurfViewModel.setDuration(
                    TimeFormater.EpochMilliToMilitaryTime(trackingDataPoint.getElapsedTime()));
            windsurfViewModel.setCourse((int) trackingDataPoint.getLocation().getBearing());
            windsurfViewModel
                    .setAverageCourse((int) windsurfViewModel.getExercise().getAverageCourse());
            windsurfViewModel
                    .setDistance(windsurfViewModel.getExercise()
                            .getCurrentDistance() / 1000);
            windsurfViewModel
                    .setSpeed((int) (trackingDataPoint.getLocation().getSpeed() * 3.6f));

            Log.d(TAG, "trackingLoop: Entries " + windsurfViewModel.getExercise().size());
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
            switch (Objects.requireNonNull(windsurfViewModel.getTrackingState().getValue())) {
                case ACTIVE:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to pause");
                    switchTrackingState(TrackingState.PAUSED);
                    break;
                case FINISHED:
                    exerciseService.reset();
                    windsurfViewModel.resetValues();
                case INITIAL:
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
                windsurfViewModel.setTrackingState(TrackingState.PAUSED);
                exerciseService.pause();
                break;
            case FINISHED:
                ((MainActivity) requireActivity()).lockNavigation(false, false);
                windsurfViewModel.setTrackingState(TrackingState.FINISHED);
                break;
            case ACTIVE:
                ((MainActivity) requireActivity()).lockNavigation(true, true);
                windsurfViewModel.setTrackingState(TrackingState.ACTIVE);
                exerciseService.start();
                break;
        }
        Log.d(TAG, "switchTrackingState: Switched to state: " + trackingState.name());
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.appbar_context_windsurf, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        NavController navController = Navigation.findNavController(requireActivity(),
                R.id.nav_host_fragment_content_main);
        if (item.getItemId() == R.id.action_track) {
            navController.navigate(R.id.action_nav_tracking_windsurf_to_nav_tracking_windsurf_track);
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        ExerciseService.ExerciseBinder binder = (ExerciseService.ExerciseBinder) iBinder;
        exerciseService = binder.getService();
        if(exerciseService.isExerciseRunning()) {
            windsurfViewModel.setExercise(exerciseService.getExercise());
        }
        exerciseService.addServiceReadyToTrackListener(readyToTrackListener);
        exerciseService.addOnNewTrackingPointListener(trackingLoop);
        Log.d(TAG, "onServiceConnected: Service connected");
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {

    }
}