package de.hsfl.ws2021mobcom.gruppe1.fitapp.service;

import android.app.Activity;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.location.Location;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import de.hsfl.tjwa.blheartrateconnection.HeartSensorController;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.settings.HeartRateSensorMode;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.Exercise;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingDataPoint;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;

public class ExerciseService extends Service {

    private final String TAG = "Exercise Service";

    private boolean exerciseRunning = false;

    // Binder given to clients
    private final IBinder binder = new ExerciseBinder();

    // Services
    LocationService locationService;

    // Listeners
    private boolean serviceReadyToTrack = false;
    private final ArrayList<OnReadyToTrackListener>
            readyToTrackListeners = new ArrayList<OnReadyToTrackListener>();
    private final ArrayList<ExerciseService.OnNewTrackingPointListener>
            newTrackingPointListeners = new ArrayList<>();
    private final ArrayList<ExerciseService.OnExerciseUpdatedListener>
            exerciseUpdatedListeners = new ArrayList<>();

    // Scheduler
    private long elapsedMillis = 0;
    private int updateInterval = 500;
    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    ScheduledFuture<?> repeatingTask;

    // Exercise configuration
    TrackingType trackingType = TrackingType.UNKNOWN;
    boolean heartrateTrackingEnabled = false;

    // Heart sensor
    HeartSensorController heartSensorController;
    HeartRateSensorMode heartRateSensorMode;
    Activity heartSensorContext;

    // Data
    Exercise exercise;


    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        applyConfiguration(intent);
        return Service.START_REDELIVER_INTENT;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        applyConfiguration(intent);
        return this.binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        return super.onUnbind(intent);
    }

    public void applyConfiguration(Intent intent) {
        if (intent.hasExtra("TRACKING_TYPE")
                && intent.getSerializableExtra("TRACKING_TYPE") instanceof TrackingType) {
            this.trackingType = (TrackingType) intent.getSerializableExtra("TRACKING_TYPE");
        } else {
            this.trackingType = TrackingType.UNKNOWN;
        }

        this.updateInterval = intent.getIntExtra("UPDATE_INTERVAL", 500);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        if (locationService == null) {
            // Bind location service
            Intent locationServiceIntent = new Intent(this, LocationService.class);

            bindService(locationServiceIntent,
                    locationServiceConnection, Context.BIND_AUTO_CREATE);

            scheduler = Executors.newSingleThreadScheduledExecutor();

            exercise = new Exercise(trackingType);
        }

        Log.d(TAG, "onCreate: Service created");
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "onDestroy: Service has been terminated");
        if (heartrateTrackingEnabled) {
            heartSensorController.stopAll();
        }
        scheduler.shutdown();
        unbindService(locationServiceConnection);
        super.onDestroy();
    }

    public void start() {
        if (serviceReadyToTrack) {
            repeatingTask = scheduler.scheduleAtFixedRate(this::loop, 0,
                    updateInterval, TimeUnit.MILLISECONDS);
            exerciseRunning = true;
        } else {
            throw new IllegalStateException("Service is not ready.");
        }
    }

    public void pause() {
        if (repeatingTask != null && !repeatingTask.isCancelled()) {
            repeatingTask.cancel(true);
        }
    }

    public void reset() {
        if (repeatingTask != null && !repeatingTask.isCancelled()) {
            repeatingTask.cancel(true);
        }
        exercise = new Exercise(trackingType);
        elapsedMillis = 0;
        exerciseRunning = false;
    }

    private void loop() {
        try {
            Location currentLocation = locationService.getCurrentLocation();
            TrackingDataPoint trackingDataPoint;
            if (heartrateTrackingEnabled){
                trackingDataPoint =
                        new TrackingDataPoint(elapsedMillis, currentLocation,
                                Objects.requireNonNull(heartSensorController.getHeartRate()
                                        .getValue()));
            } else {
                trackingDataPoint = new TrackingDataPoint(elapsedMillis, currentLocation);
            }
            addTrackingDataPoint(trackingDataPoint);
            elapsedMillis += updateInterval;
        } catch (Exception e) {
            Log.e(TAG, "loop: ", e);
        }
    }

    private void addTrackingDataPoint(TrackingDataPoint dataPoint) {
        exercise.add(dataPoint);

        // Notify exercise update listener
        for (OnExerciseUpdatedListener listener : ExerciseService.this.exerciseUpdatedListeners) {
            try {
                listener.onExerciseUpdated(this.exercise);
            } catch (Exception e) {
                Log.e(TAG, "addTrackingDataPoint: ", e);
            }
        }

        // Notify on new tracking data point
        for (OnNewTrackingPointListener listener : ExerciseService.this.newTrackingPointListeners) {
            try {
                listener.onNewTrackingPoint(dataPoint);
            } catch (Exception e) {
                Log.e(TAG, "addTrackingDataPoint: ", e);
            }
        }
    }

    private void checkAndNotifyServiceReady() {
        if (locationService != null) {
            if (heartrateTrackingEnabled) {
                if (heartRateSensorMode == HeartRateSensorMode.SIMULATED) {
                    serviceReadyToTrack = true;
                    heartSensorController.startSimulation(500);
                } else {
                    if (Objects.requireNonNull(heartSensorController.isConnected().getValue())) {
                        serviceReadyToTrack = true;
                    } else {
                        heartSensorController.startBluetooth(true);
                        heartSensorController.isConnected()
                                .observeForever(bluetoothHeartRateConnectedCallback);
                    }
                }
            } else {
                serviceReadyToTrack = true;
            }
        }

        if (serviceReadyToTrack) {
            for (OnReadyToTrackListener listener : readyToTrackListeners) {
                listener.onReadyToTrack();
            }
        }
    }

    Observer<Boolean> bluetoothHeartRateConnectedCallback = new Observer<Boolean>() {
        @Override
        public void onChanged(Boolean isConnected) {
            if (isConnected) {
                checkAndNotifyServiceReady();
            }
        }
    };

    public void trackHeartbeat(boolean track, HeartRateSensorMode mode, Activity activity){
        if (track) {
            heartSensorController = new HeartSensorController(activity);
            heartrateTrackingEnabled = true;
            heartRateSensorMode = mode;
            heartSensorContext = activity;
            if (mode == HeartRateSensorMode.SIMULATED) {
                checkAndNotifyServiceReady();
            }
        } else {
            heartSensorController = null;
            heartrateTrackingEnabled = false;
        }
    }

    public Exercise getExercise() {
        return exercise;
    }

    public boolean isExerciseRunning() {
        return exerciseRunning;
    }

    public boolean isServiceReadyToTrack() {
        return serviceReadyToTrack;
    }

    public void addServiceReadyToTrackListener(OnReadyToTrackListener readyToTrackListener) {
        readyToTrackListeners.add(readyToTrackListener);
        if (serviceReadyToTrack) {
            readyToTrackListener.onReadyToTrack();
        }
    }

    public void removeServiceReadyToTrackListener(OnReadyToTrackListener readyToTrackListener) {
        readyToTrackListeners.remove(readyToTrackListener);
    }

    public void addOnNewTrackingPointListener(OnNewTrackingPointListener newTrackingPointListener) {
        newTrackingPointListeners.add(newTrackingPointListener);
    }

    public void removeOnNewTrackingPointListener(OnNewTrackingPointListener newTrackingPointListener) {
        newTrackingPointListeners.remove(newTrackingPointListener);
    }

    public void addOnExerciseUpdatedListener(OnExerciseUpdatedListener exerciseUpdatedListener) {
        exerciseUpdatedListeners.add(exerciseUpdatedListener);
    }

    public void removeOnExerciseUpdatedListener(OnExerciseUpdatedListener exerciseUpdatedListener) {
        exerciseUpdatedListeners.remove(exerciseUpdatedListener);
    }

    /**
     * Class used for the client Binder to bind a exercise service
     */
    public class ExerciseBinder extends Binder {
        public ExerciseService getService() {
            // Return this instance of LocationService so clients can call public methods
            return ExerciseService.this;
        }
    }

    public interface OnReadyToTrackListener {
        public void onReadyToTrack();
    }

    public interface OnNewTrackingPointListener {
        public void onNewTrackingPoint(TrackingDataPoint trackingDataPoint);
    }

    public interface OnExerciseUpdatedListener {
        public void onExerciseUpdated(Exercise exercise);
    }


    private final ServiceConnection locationServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            LocationService.LocationBinder binder = (LocationService.LocationBinder) iBinder;
            locationService = binder.getService();
            locationService.addPositionFixedListener(ExerciseService.this::checkAndNotifyServiceReady);
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {

        }
    };
}
