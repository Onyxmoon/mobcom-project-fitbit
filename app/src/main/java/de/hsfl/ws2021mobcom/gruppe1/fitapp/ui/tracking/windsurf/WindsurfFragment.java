package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.osmdroid.util.GeoPoint;

import java.util.ArrayList;
import java.util.Objects;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.MainActivity;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingBikerunBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingWindsurfBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingDataPoint;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.service.ExerciseService;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingControl;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general.TrackingState;

public class WindsurfFragment extends Fragment implements ServiceConnection, SensorEventListener {

    private final String TAG = "WindsurfFragment";

    // View bindings
    private WindsurfViewModel windsurfViewModel;
    private FragmentTrackingWindsurfBinding binding;
    private TrackingControl trackingControl;

    // Services
    private ExerciseService exerciseService;

    // Sensors
    private final float[] accelerometerReading = new float[3];
    private final float[] magnetometerReading = new float[3];
    private boolean compassAvailable;
    SensorManager sensorManager;
    Sensor accelerometer;
    Sensor magnetometer;
    private int azimuth;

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
        binding.trackingControl.fabMain.setEnabled(false);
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

        // Bind sensor for live bearing
        sensorManager = (SensorManager) requireActivity()
                .getSystemService(Context.SENSOR_SERVICE);

        accelerometer = sensorManager.getDefaultSensor( Sensor.TYPE_ACCELEROMETER );
        boolean accelerometerAvailable = sensorManager
                .registerListener( this, accelerometer, SensorManager.SENSOR_DELAY_GAME );

        magnetometer = sensorManager.getDefaultSensor( Sensor.TYPE_MAGNETIC_FIELD );
        boolean magneticCompassAvailable = sensorManager
                .registerListener( this, magnetometer, SensorManager.SENSOR_DELAY_GAME );

        if ( accelerometerAvailable && magneticCompassAvailable ) {
            compassAvailable = true;
        } else {
            compassAvailable = false;
            sensorManager.unregisterListener(this);
        }

        return binding.getRoot();
    }

    private void trackingLoop(TrackingDataPoint trackingDataPoint) {
        windsurfViewModel.getExcercise().add(trackingDataPoint);
        Log.d(TAG, "trackingLoop: Entries " + windsurfViewModel.getExcercise().size());
        // If compass not active, use gps direction for live course
        if (!compassAvailable) {
            windsurfViewModel.setCourse((int) trackingDataPoint.getLocation().getBearing());
        }
    }

    private void onExerciseServiceReady() {
        binding.trackingControl.fabMain.setEnabled(true);
    }

    private void onTrackingControlClicked(View view) {
        if (view.getId() == R.id.fabMain) {
            switch (Objects.requireNonNull(windsurfViewModel.getTrackingState().getValue())) {
                case ACTIVE:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to pause");
                    switchTrackingState(TrackingState.PAUSED);
                    break;
                case FINISHED:
                case INITIAL:
                case PAUSED:
                    Log.d(TAG, "onTrackingControlClicked: Switch state to active");
                    switchTrackingState(TrackingState.ACTIVE);
                    break;
            }
        } else if (view.getId() == R.id.fabFinish) {
            Log.d(TAG, "onTrackingControlClicked: Switch state to finished");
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
                ((MainActivity) requireActivity()).lockNavigation(false);
                windsurfViewModel.setTrackingState(TrackingState.FINISHED);
                exerciseService.reset();
                break;
            case ACTIVE:
                ((MainActivity) requireActivity()).lockNavigation(true);
                windsurfViewModel.setTrackingState(TrackingState.ACTIVE);
                exerciseService.start();
                break;
        }
        Log.d(TAG, "switchTrackingState: Switched to state: " + trackingState.name());
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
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
        exerciseService.addServiceReadyToTrackListener(this::onExerciseServiceReady);
        exerciseService.addOnNewTrackingPointListener(this::trackingLoop);
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {

    }

    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {

        if (sensorEvent.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float[] temp = sensorEvent.values.clone();
            for (int i = 0; i < sensorEvent.values.clone().length; i++) {
                accelerometerReading[i] = accelerometerReading[i]
                        + 0.15f * (temp[i] - accelerometerReading[i]);
            }
        } else if (sensorEvent.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            float[] temp = sensorEvent.values.clone();
            for (int i = 0; i < sensorEvent.values.clone().length; i++) {
                magnetometerReading[i] = magnetometerReading[i]
                        + 0.15f * (temp[i] - magnetometerReading[i]);
            }
        }

        float Ax = accelerometerReading[0];
        float Ay = accelerometerReading[1];
        float Az = accelerometerReading[2];

        float Ex = magnetometerReading[0];
        float Ey = magnetometerReading[1];
        float Ez = magnetometerReading[2];

        //cross product of the magnetic field vector and the gravity vector
        float Hx = Ey * Az - Ez * Ay;
        float Hy = Ez * Ax - Ex * Az;
        float Hz = Ex * Ay - Ey * Ax;

        //normalize the values of resulting vector
        final float invH = 1.0f / (float) Math.sqrt(Hx * Hx + Hy * Hy + Hz * Hz);
        Hx *= invH;
        Hy *= invH;
        Hz *= invH;

        //normalize the values of gravity vector
        final float invA = 1.0f / (float) Math.sqrt(Ax * Ax + Ay * Ay + Az * Az);
        Ax *= invA;
        Ay *= invA;
        Az *= invA;

        //cross product of the gravity vector and the new vector H
        final float Mx = Ay * Hz - Az * Hy;
        final float My = Az * Hx - Ax * Hz;
        final float Mz = Ax * Hy - Ay * Hx;

        //arctangent to obtain heading in radians
        azimuth = ((int) Math.toDegrees((float) Math.atan2(Hy, My)) + 360) % 360;

        windsurfViewModel.setCourse(azimuth);

        Log.d(TAG, "onSensorChanged: azimuth : " + azimuth);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {

    }
}