package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.subfragment;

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
import androidx.preference.PreferenceManager;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.compass.CompassOverlay;
import org.osmdroid.views.overlay.compass.InternalCompassOrientationProvider;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.BuildConfig;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.MainActivity;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingSubfragmentTrackBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingDataPoint;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.service.ExerciseService;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingControl;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingState;

public abstract class SubTrackFragment extends Fragment implements ServiceConnection {

    private final String TAG = "SubTrackFragment";

    // ViewModels
    private TrackingViewModel trackingViewModel;
    private FragmentTrackingSubfragmentTrackBinding binding;
    private TrackingControl trackingControl;

    // Services
    public ExerciseService exerciseService;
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

        trackingViewModel = provideViewModel();

        binding = FragmentTrackingSubfragmentTrackBinding.inflate(inflater, container, false);
        binding.setViewModel(trackingViewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());

        // Tracking control
        trackingControl = new TrackingControl(binding.trackingControl);
        trackingControl.setOnClickListener(this::onTrackingControlClicked);
        trackingViewModel.getTrackingState().observe(getViewLifecycleOwner(), trackingState ->
                trackingControl.updateTrackingControlState(trackingState));
        trackingControl.updateTrackingControlState(Objects
                .requireNonNull(trackingViewModel.getTrackingState().getValue()));

        // Button listener
        binding.fabCenter.setOnClickListener(this::onCenterClicked);

        // Bind exercise service
        Intent exerciseServiceIntent = new Intent(requireActivity(), ExerciseService.class);
        requireActivity().bindService(exerciseServiceIntent, this, Context.BIND_AUTO_CREATE);
        sp = PreferenceManager.getDefaultSharedPreferences(requireContext());

        prepareMap();

        return binding.getRoot();
    }

    protected abstract TrackingViewModel provideViewModel();

    private void prepareMap() {
        // Map configuration
        Configuration.getInstance().load(requireContext().getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(requireContext()
                        .getApplicationContext()));
        Configuration.getInstance().setUserAgentValue(BuildConfig.APPLICATION_ID);
        binding.trackMap.setTileSource(TileSourceFactory.MAPNIK);
        // Map touch controller
        binding.trackMap.setMultiTouchControls(true);
        binding.trackMap.getZoomController()
                .setVisibility(CustomZoomButtonsController.Visibility.NEVER);

        // Add a location overlay
        GpsMyLocationProvider gpsLocationProvider = new GpsMyLocationProvider(requireContext());
        gpsLocationProvider.setLocationUpdateMinTime(UPDATE_INTERVAL);
        gpsLocationProvider.setLocationUpdateMinDistance(0.1f);
        locationOverlay = new MyLocationNewOverlay(gpsLocationProvider, binding.trackMap);
        locationOverlay.enableMyLocation();
        locationOverlay.enableFollowLocation();
        locationOverlay.setDrawAccuracyEnabled(true);
        binding.trackMap.getOverlays().add(locationOverlay);

        // Add a Polyline overlay (recover from view model if necessary)
        trackOverlay = new Polyline(binding.trackMap);
        trackOverlay.setPoints(getGeoPointsList());
        binding.trackMap.getOverlays().add(trackOverlay);

        // Default zoom and start point
        mapController = binding.trackMap.getController();
        mapController.zoomTo(19.5);
        GeoPoint startPoint = new GeoPoint(54.784, 9.439);
        if (trackingViewModel.getExercise().size() > 0) {
            startPoint = new GeoPoint(trackingViewModel.getExercise()
                    .get(trackingViewModel.getExercise().size() - 1).getLocation());
        }
        mapController.setCenter(startPoint);
        mapController.animateTo(startPoint);
        mapController.stopAnimation(true);
    }

    private void onCenterClicked(View view) {
        locationOverlay.enableFollowLocation();
    }

    private void onTrackingControlClicked(View view) {
        if (view.getId() == R.id.fabMain) {
            switch (Objects.requireNonNull(trackingViewModel.getTrackingState().getValue())) {
                case ACTIVE:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to pause");
                    switchTrackingState(TrackingState.PAUSED);
                    break;
                case FINISHED:
                    trackingViewModel.resetValues();
                    trackOverlay.setPoints(getGeoPointsList());
                    binding.trackMap.invalidate();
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
                trackingViewModel.setTrackingState(TrackingState.PAUSED);
                exerciseService.pause();
                break;
            case FINISHED:
                ((MainActivity) requireActivity()).lockNavigation(false, false);
                trackingViewModel.setTrackingState(TrackingState.FINISHED);
                break;
            case ACTIVE:
                ((MainActivity) requireActivity()).lockNavigation(false, false);
                trackingViewModel.setTrackingState(TrackingState.ACTIVE);
                exerciseService.start();
                break;
        }
        Log.d(TAG, "switchTrackingState: Switched to state: " + trackingState.name());
    }

    private final ExerciseService.OnNewTrackingPointListener trackingLoop =
            new ExerciseService.OnNewTrackingPointListener() {
                @Override
                public void onNewTrackingPoint(TrackingDataPoint trackingDataPoint) {
                    trackingViewModel.getExercise().add(trackingDataPoint);
                    Log.d(TAG, "onNewTrackingPoint: " + trackingDataPoint);
                    Log.d(TAG, "trackingLoop: Entries " + trackingViewModel.getExercise().size());
                    Log.d(TAG, "trackingLoop: Current Speed: " + trackingViewModel.getExercise().getCurrentSpeed() * 3.6f);
                    int speedKMH = (int) (trackingViewModel.getExercise().getCurrentSpeed() * 3.6f);
                    trackingViewModel.setSpeed(speedKMH);
                    trackOverlay.addPoint(new GeoPoint(trackingDataPoint.getLocation()));
                }
            };

    private final ExerciseService.OnReadyToTrackListener readyToTrackListener
            = new ExerciseService.OnReadyToTrackListener() {
        @Override
        public void onReadyToTrack() {
            binding.trackingControl.fabMain.setEnabled(true);
            binding.fabCenter.setEnabled(true);
        }
    };


    @Override
    public void onResume() {
        super.onResume();
        if (exerciseService != null && exerciseService.isServiceReadyToTrack()) {
            binding.trackingControl.fabMain.setEnabled(true);
        }

        if (trackingViewModel.getTrackingState().getValue() == TrackingState.ACTIVE ||
        trackingViewModel.getTrackingState().getValue() == TrackingState.PAUSED) {
            ((MainActivity) requireActivity()).lockNavigation(false, false);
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

    private List<GeoPoint> getGeoPointsList() {
        List<GeoPoint> geoPoints = new ArrayList<>();
        for (TrackingDataPoint trackingDataPoint : trackingViewModel.getExercise()) {
            geoPoints.add(new GeoPoint(trackingDataPoint.getLocation()));
        }
        return geoPoints;
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        ExerciseService.ExerciseBinder binder = (ExerciseService.ExerciseBinder) iBinder;
        exerciseService = binder.getService();
        if(exerciseService.isExerciseRunning()) {
            trackingViewModel.setExercise(exerciseService.getExercise());
        }
        exerciseService.addServiceReadyToTrackListener(readyToTrackListener);
        exerciseService.addOnNewTrackingPointListener(trackingLoop);
        Log.d(TAG, "onServiceConnected: Service connected");
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {

    }

}