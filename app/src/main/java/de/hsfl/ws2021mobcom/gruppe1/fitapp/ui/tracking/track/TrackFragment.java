package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.track;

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

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.BuildConfig;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.MainActivity;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingTrackBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingDataPoint;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.service.ExerciseService;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingControl;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingState;

public class TrackFragment extends Fragment implements ServiceConnection {

    private final String TAG = "TrackFragment";

    // ViewBindings
    private TrackViewModel trackViewModel;
    private FragmentTrackingTrackBinding binding;
    private TrackingControl trackingControl;

    // Services
    private ExerciseService exerciseService;
    SharedPreferences sp;

    // Scheduler
    private final int UPDATE_INTERVAL = 500;

    // Map specific
    IMapController mapController;
    MyLocationNewOverlay locationOverlay;
    Polyline trackOverlay;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        trackViewModel =
                new ViewModelProvider(this).get(TrackViewModel.class);

        // Binding
        binding = FragmentTrackingTrackBinding.inflate(inflater, container, false);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setViewModel(trackViewModel);

        // Tracking control
        binding.trackingControl.fabMain.setEnabled(false);
        trackingControl = new TrackingControl(binding.trackingControl);
        trackingControl.setOnClickListener(this::onTrackingControlClicked);
        trackViewModel.getTrackingState().observe(getViewLifecycleOwner(), trackingState ->
                trackingControl.updateTrackingControlState(trackingState));

        // Button listener
        binding.fabCenter.setOnClickListener(this::onCenterClicked);

        // Map configuration
        Configuration.getInstance().load(requireContext().getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(requireContext()
                        .getApplicationContext()));
        Configuration.getInstance().setUserAgentValue(BuildConfig.APPLICATION_ID);
        binding.trackMap.setTileSource(TileSourceFactory.MAPNIK);
        // Default zoom and start point
        mapController = binding.trackMap.getController();
        mapController.zoomTo(19.5);
        GeoPoint startPoint = new GeoPoint(54.784, 9.439);
        mapController.setCenter(startPoint);
        mapController.animateTo(startPoint);
        // Map touch controller
        binding.trackMap.setMultiTouchControls(true);
        binding.trackMap.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.NEVER);
        // Location overlay
        GpsMyLocationProvider gpsLocationProvider = new GpsMyLocationProvider(requireContext());
        gpsLocationProvider.setLocationUpdateMinTime(UPDATE_INTERVAL);
        gpsLocationProvider.setLocationUpdateMinDistance(0.1f);
        locationOverlay = new MyLocationNewOverlay(gpsLocationProvider, binding.trackMap);
        locationOverlay.enableMyLocation();
        locationOverlay.enableFollowLocation();
        locationOverlay.setDrawAccuracyEnabled(true);
        binding.trackMap.getOverlays().add(locationOverlay);
        // Polyline overlay (recover from view model if necessary)
        trackOverlay = new Polyline(binding.trackMap);
        trackOverlay.setPoints(getGeoPointsList());
        binding.trackMap.getOverlays().add(trackOverlay);


        switchTrackingState(Objects.requireNonNull(trackViewModel.getTrackingState().getValue()));

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Bind exercise service
        Intent exerciseServiceIntent = new Intent(requireActivity(), ExerciseService.class);
        exerciseServiceIntent.putExtra("UPDATE_INTERVAL", UPDATE_INTERVAL);
        exerciseServiceIntent.putExtra("TRACKING_TYPE",
                trackViewModel.getTrackingType().getValue());

        requireActivity().bindService(exerciseServiceIntent, this, Context.BIND_AUTO_CREATE);
        sp = PreferenceManager.getDefaultSharedPreferences(requireContext());

        BottomSheetBehavior.from(binding.trackCard)
                .setHideable(true);
        BottomSheetBehavior.from(binding.trackCard)
                .setState(BottomSheetBehavior.STATE_HIDDEN);
    }

    @Override
    public void onDestroyView() {
        binding = null;
        exerciseService.removeOnNewTrackingPointListener(trackingLoop);
        exerciseService.removeServiceReadyToTrackListener(readyToTrackListener);
        requireActivity().unbindService(this);
        super.onDestroyView();
    }



    private List<GeoPoint> getGeoPointsList() {
        List<GeoPoint> geoPoints = new ArrayList<>();
        for (TrackingDataPoint trackingDataPoint : trackViewModel.getExercise()) {
            geoPoints.add(new GeoPoint(trackingDataPoint.getLocation()));
        }
        return geoPoints;
    }

    private void onTrackingControlClicked(View view) {
        if (view.getId() == R.id.fabMain) {
            switch (Objects.requireNonNull(trackViewModel.getTrackingState().getValue())) {
                case ACTIVE:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to pause");
                    switchTrackingState(TrackingState.PAUSED);
                    break;
                case FINISHED:
                    trackViewModel.getExercise().removeAll(trackViewModel.getExercise());
                    trackOverlay.setPoints(new ArrayList<GeoPoint>());
                    binding.trackMap.invalidate();
                case INITIAL:
                    if (exerciseService != null) exerciseService.reset();
                case PAUSED:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to active");
                    switchTrackingState(TrackingState.ACTIVE);
                    BottomSheetBehavior.from(binding.trackCard)
                            .setHideable(false);
                    BottomSheetBehavior.from(binding.trackCard)
                            .setState(BottomSheetBehavior.STATE_COLLAPSED);
                    break;
            }
        } else if (view.getId() == R.id.fabFinish) {
            Log.d(TAG, "onTrackingControlClicked: Switch state to finished");
            sp.edit().putInt("tracking_count", sp.getInt("tracking_count", 0) + 1).apply();
            switchTrackingState(TrackingState.FINISHED);
            BottomSheetBehavior.from(binding.trackCard)
                    .setHideable(true);
            BottomSheetBehavior.from(binding.trackCard)
                    .setState(BottomSheetBehavior.STATE_HIDDEN);
        }
    }

    private void onCenterClicked(View view) {
        locationOverlay.enableFollowLocation();
    }

    private void switchTrackingState(TrackingState trackingState) {
        switch (trackingState) {
            case INITIAL:
                break;
            case PAUSED:
                trackViewModel.setTrackingState(TrackingState.PAUSED);
                exerciseService.pause();
                break;
            case FINISHED:
                ((MainActivity) requireActivity()).lockNavigation(false, false);
                trackViewModel.setTrackingState(TrackingState.FINISHED);
                exerciseService.reset();
                break;
            case ACTIVE:
                ((MainActivity) requireActivity()).lockNavigation(true, true);
                trackViewModel.setTrackingState(TrackingState.ACTIVE);
                exerciseService.start();
                break;
        }
        Log.d(TAG, "switchTrackingState: Switched to state: " + trackingState.name());
    }

    ExerciseService.OnNewTrackingPointListener trackingLoop = new ExerciseService.OnNewTrackingPointListener() {
        @Override
        public void onNewTrackingPoint(TrackingDataPoint trackingDataPoint) {
            trackViewModel.getExercise().add(trackingDataPoint);
            Log.d(TAG, "trackingLoop: Entries " + trackViewModel.getExercise().size());
            Log.d(TAG, "trackingLoop: Current Speed: " + trackViewModel.getExercise().getCurrentSpeed() * 3.6f);
            int speedKMH = (int) (trackViewModel.getExercise().getCurrentSpeed() * 3.6f);
            trackViewModel.updateSpeed(String.valueOf(speedKMH));
            trackOverlay.addPoint(new GeoPoint(trackingDataPoint.getLocation()));
        }
    };

    ExerciseService.OnReadyToTrackListener readyToTrackListener = new ExerciseService.OnReadyToTrackListener() {
        @Override
        public void onReadyToTrack() {
            binding.trackingControl.fabMain.setEnabled(true);
            binding.fabCenter.setEnabled(true);
        }
    };

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        ExerciseService.ExerciseBinder binder = (ExerciseService.ExerciseBinder) iBinder;
        exerciseService = binder.getService();
        exerciseService.addServiceReadyToTrackListener(readyToTrackListener);
        exerciseService.addOnNewTrackingPointListener(trackingLoop);
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {

    }
}