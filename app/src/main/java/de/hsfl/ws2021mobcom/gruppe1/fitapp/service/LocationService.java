package de.hsfl.ws2021mobcom.gruppe1.fitapp.service;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.PermissionChecker;

import java.util.ArrayList;

public class LocationService extends Service implements LocationListener {
    private final String TAG = "LocationService";

    // Binder given to clients
    private final IBinder binder = new LocationBinder();

    // Location manager
    private LocationManager locationManager;
    private Location currentLocation ;
    private boolean isLocationAlreadyFixed;

    // Listeners
    private final ArrayList<OnLocationFixedListener> listeners = new ArrayList<>();

    @Override
    public void onCreate() {
        if (PermissionChecker.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PermissionChecker.PERMISSION_GRANTED) {
            locationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);
            startLocationUpdates();
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return this.binder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return Service.START_STICKY;
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "onDestroy: Service has been terminated");
        // Disable location updates from manager
        locationManager.removeUpdates(this);
        super.onDestroy();
    }

    @SuppressLint("MissingPermission")
    private void startLocationUpdates() {
        Criteria locationCriteria = new Criteria();

        locationCriteria.setAccuracy(Criteria.ACCURACY_FINE);
        locationCriteria.setPowerRequirement(Criteria.POWER_MEDIUM);

        String locationProvider = locationManager.getBestProvider(locationCriteria,
                true);

        Log.d(TAG, String.format("Service location provider is %s", locationProvider));

        currentLocation = locationManager.getLastKnownLocation(locationProvider);
        locationManager.requestLocationUpdates(locationManager
                        .getBestProvider(locationCriteria, true), 50,
                0, this);

        Log.d(TAG, "Service now refreshing location with updates");
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        /*
        Log.d(TAG, "Latitude is " + location.getLatitude());
        Log.d(TAG, "Longitude is " + location.getLongitude());
        Log.d(TAG, "Altitude is " + location.getAltitude());
        Log.d(TAG, "Speed is " + location.getSpeed());
        Log.d(TAG, "Accuracy is " + location.getAccuracy());
        Log.d(TAG, "Bearing is " + location.getBearing());
        */

        Log.d(TAG, "onLocationChanged: Updated position: " + location);
        currentLocation = location;

        if (!isLocationAlreadyFixed) {
            for (OnLocationFixedListener onLocationFixedListener : this.listeners) {
                onLocationFixedListener.onLocationFixed();
            }
            isLocationAlreadyFixed = true;
        }
    }

    @Override
    public void onProviderDisabled(@NonNull String provider) {
        Log.d(TAG, "onProviderDisabled: " + provider + " has been disabled.");
    }

    @Override
    public void onProviderEnabled(@NonNull String provider) {
        Log.d(TAG, "onProviderEnabled: " + provider + " has been enabled.");
    }

    public void addPositionFixedListener(OnLocationFixedListener locationFixedListener) {
        listeners.add(locationFixedListener);
        if (isLocationAlreadyFixed) {
            locationFixedListener.onLocationFixed();
        }
    }

    public Location getCurrentLocation() {
        return this.currentLocation;
    }

    /**
     * Class used for the client Binder to bind a location service
     */
    public class LocationBinder extends Binder {
        public LocationService getService() {
            // Return this instance of LocationService so clients can call public methods
            return LocationService.this;
        }
    }

    public interface OnLocationFixedListener {
        public void onLocationFixed();
    }
}


