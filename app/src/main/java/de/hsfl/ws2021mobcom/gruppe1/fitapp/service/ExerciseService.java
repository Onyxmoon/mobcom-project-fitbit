package de.hsfl.ws2021mobcom.gruppe1.fitapp.service;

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

import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.Exercise;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingDataPoint;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.model.tracking.TrackingType;

public class ExerciseService extends Service {

    private final String TAG = "Exercise Service";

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

    public void applyConfiguration(Intent intent) {
        if (intent.hasExtra("TRACKING_TYPE")
                && intent.getSerializableExtra("TRACKING_TYPE") instanceof TrackingType) {
            this.trackingType = (TrackingType) intent.getSerializableExtra("TRACKING_TYPE");
        } else {
            this.trackingType = TrackingType.UNKNOWN;
        }

        this.updateInterval = intent.getIntExtra("UPDATE_INTERVAL", 500);

        // TODO: SharedPreferences nach Heartratesensor abfragen
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // Bind location service
        Intent locationServiceIntent = new Intent(this, LocationService.class);

        bindService(locationServiceIntent,
                locationServiceConnection, Context.BIND_AUTO_CREATE);

        scheduler = Executors.newSingleThreadScheduledExecutor();

        exercise = new Exercise(trackingType);

        Log.d(TAG, "onCreate: Service created");
    }

    @Override
    public void onDestroy() {
        scheduler.shutdown();
        super.onDestroy();
    }

    public void start() {
        if (serviceReadyToTrack) {
            repeatingTask = scheduler.scheduleAtFixedRate(this::loop, 0,
                    updateInterval, TimeUnit.MILLISECONDS);
        } else {
            throw new IllegalStateException("Service is not ready.");
        }
    }

    public void pause() {
        if (!repeatingTask.isCancelled()) {
            repeatingTask.cancel(true);
        }
    }

    public void reset() {
        if (!repeatingTask.isCancelled()) {
            repeatingTask.cancel(true);
        }
        exercise = new Exercise(trackingType);
        elapsedMillis = 0;

    }

    private void loop() {
        try {
            Log.d(TAG, "loop: ");
            Location currentLocation = locationService.getCurrentLocation();
            TrackingDataPoint trackingDataPoint;
            if (heartrateTrackingEnabled){
                trackingDataPoint = new TrackingDataPoint(elapsedMillis, currentLocation, 0);
                // TODO: Hearrate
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
        for (OnExerciseUpdatedListener listener : exerciseUpdatedListeners) {
            listener.onExerciseUpdated(this.exercise);
        }

        // Notify on new tracking data point
        for (OnNewTrackingPointListener listener : newTrackingPointListeners) {
            listener.onNewTrackingPoint(dataPoint);
        }
    }

    private void checkAndNotifyServiceReady() {
        if (locationService != null) {
            if (heartrateTrackingEnabled) {
                // TODO: HeartTracking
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

    public Exercise getExercise() {
        return exercise;
    }

    public long getElapsedMillis() {
        return elapsedMillis;
    }

    public void addServiceReadyToTrackListener(OnReadyToTrackListener readyToTrackListener) {
        readyToTrackListeners.add(readyToTrackListener);
        if (serviceReadyToTrack) {
            readyToTrackListener.onReadyToTrack();
        }
    }

    public void addOnNewTrackingPointListener(OnNewTrackingPointListener newTrackingPointListener) {
        newTrackingPointListeners.add(newTrackingPointListener);
    }

    public void addOnExerciseUpdatedListener(OnExerciseUpdatedListener exerciseUpdatedListener) {
        exerciseUpdatedListeners.add(exerciseUpdatedListener);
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
