package de.hsfl.ws2021mobcom.gruppe1.fitapp;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.transition.TransitionManager;

import java.util.ArrayList;
import java.util.Objects;

import de.hsfl.tjwa.blheartrateconnection.HeartSensorController;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.ActivityMainBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.NavHeaderMainBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.service.ExerciseService;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.date.DateInterpreter;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.res.KeyValueArrayHelper;

public class MainActivity extends AppCompatActivity
        implements PreferenceFragmentCompat.OnPreferenceStartFragmentCallback {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    private NavHeaderMainBinding navHeaderMainBinding;
    private SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener;
    private NavController.OnDestinationChangedListener onDestinationChangedListener;
    private Intent exerciseServiceIntent;
    private HeartSensorController heartSensorController;

    private final String TAG = "MainActivity";
    private boolean lockBack = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflate layouts and make main bindings
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        navHeaderMainBinding = NavHeaderMainBinding.bind(binding.navView.getHeaderView(0));

        // Set contents
        setNavHeaderContent();
        setContentView(binding.getRoot());
        setSupportActionBar(binding.appBarMain.toolbar);

        // Configure navigation drawer
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_tracking_bikerun, R.id.nav_tracking_windsurf,
                R.id.nav_tracking_sup, R.id.nav_tracking_sail, R.id.nav_tracking_cardio,
                R.id.nav_tracking_track, R.id.nav_settings)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        onDestinationChangedListener = this::onDestinationChangedListener;
        navController.addOnDestinationChangedListener(onDestinationChangedListener);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        // Reflect preferences
        onSharedPreferenceChangeListener = this::onSharedPreferenceChanged;
        PreferenceManager.getDefaultSharedPreferences(this)
                .registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);

        // Check for permissions
        checkAndRequestPermissions();

        // Prepare intent for service
        exerciseServiceIntent = new Intent(this, ExerciseService.class);

        heartSensorController = new HeartSensorController(this);
    }

    private void onDestinationChangedListener(NavController navController, NavDestination navDestination, Bundle bundle) {
        if (navDestination.getId() == R.id.nav_home
                || navDestination.getId() == R.id.nav_settings
                || navDestination.getId() == R.id.nav_settings_heartrate
                || navDestination.getId() == R.id.nav_about) {
            if (exerciseServiceIntent != null) {
                stopService(exerciseServiceIntent);
            }
        } else {
            startService(exerciseServiceIntent);
        }
    }

    public void lockNavigation(boolean lockDrawer, boolean lockBack) {
        DrawerLayout drawer = binding.drawerLayout;
        this.lockBack = lockBack;
        if (lockDrawer) {
            drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            TransitionManager.beginDelayedTransition(binding.appBarMain.toolbar);

            Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
        } else {
            drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
            TransitionManager.beginDelayedTransition(binding.appBarMain.toolbar);
            Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = binding.drawerLayout;
        if (lockBack) {
            Snackbar.make(binding.appBarMain.contentMain.getRoot(),
                    getString(R.string.tracking_control_warning),
                    Snackbar.LENGTH_LONG).show();
            return;
        }
        super.onBackPressed();
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    @Override
    public boolean onPreferenceStartFragment(PreferenceFragmentCompat caller, Preference pref) {
        NavController navController = Navigation.findNavController(this,
                R.id.nav_host_fragment_content_main);
        if (pref.getKey().equals("preferences_externalServices_navigate_heartrateSensor")) {
            navController.navigate(R.id.action_nav_settings_to_nav_settings_heartrate);
        }
        return true;
    }

    private void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        switch (key) {
            case "preferences_profile_name":
                navHeaderMainBinding.navHeaderName.setText(sharedPreferences
                        .getString("preferences_profile_name", ""));
                break;
            case "preferences_profile_gender":

            case "preferences_profile_birthdate":
                setNavHeaderContent();
                break;
        }
    }

    private void setNavHeaderContent() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        navHeaderMainBinding.navHeaderName
                .setText(prefs.getString("preferences_profile_name", "Anonymous"));

        String description = "";
        if (prefs.contains("preferences_profile_gender")) {
            description = KeyValueArrayHelper.keyValueMapStringString(this,
                    R.array.gender_values, R.array.gender_entries)
                    .get(prefs.getString("preferences_profile_gender", ""));
            if (prefs.contains("preferences_profile_birthdate")) {
                description += ", " +
                        DateInterpreter.dateStringToAge(
                                prefs.getString("preferences_profile_birthdate", ""));
            }
        }
        navHeaderMainBinding.navHeaderDescription
                .setText(description);
    }

    private void checkAndRequestPermissions() {
        ArrayList<String> permissionToRequest = new ArrayList<>();
        permissionToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION);
        permissionToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        permissionToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        permissionToRequest.add(Manifest.permission.BLUETOOTH);
        permissionToRequest.add(Manifest.permission.BLUETOOTH_ADMIN);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissionToRequest.add(Manifest.permission.BLUETOOTH_SCAN);
            permissionToRequest.add(Manifest.permission.BLUETOOTH_CONNECT);
        }

        this.demandLocationPermission
                .launch((String[]) permissionToRequest.toArray(new String[0]));
    }


    ActivityResultLauncher<String[]> demandLocationPermission =
            registerForActivityResult(new ActivityResultContracts
                            .RequestMultiplePermissions(), result -> {
                        Boolean fineLocationGranted = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            fineLocationGranted = result.getOrDefault(
                                    Manifest.permission.ACCESS_FINE_LOCATION, false);
                        } else {
                            fineLocationGranted = result.get(
                                    Manifest.permission.ACCESS_FINE_LOCATION);
                        }

                        Boolean coarseLocationGranted = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            coarseLocationGranted = result.getOrDefault(
                                    Manifest.permission.ACCESS_COARSE_LOCATION, false);
                        } else {
                            coarseLocationGranted = result.get(
                                    Manifest.permission.ACCESS_COARSE_LOCATION);
                        }

                        Boolean writeExternalStoragePermission = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            writeExternalStoragePermission = result.getOrDefault(
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE, false);
                        } else {
                            writeExternalStoragePermission = result.get(
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE);
                        }

                        Boolean bluetoothPermission = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            bluetoothPermission = result.getOrDefault(
                                    Manifest.permission.BLUETOOTH, false);
                        } else {
                            bluetoothPermission = result.get(
                                    Manifest.permission.BLUETOOTH);
                        }

                        Boolean bluetoothAdminPermission = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            bluetoothAdminPermission = result.getOrDefault(
                                    Manifest.permission.BLUETOOTH_ADMIN, false);
                        } else {
                            bluetoothAdminPermission = result.get(
                                    Manifest.permission.BLUETOOTH_ADMIN);
                        }

                        Boolean bluetoothScanPermission = null;
                        Boolean bluetoothConnectPermission = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            bluetoothScanPermission = result.getOrDefault(
                                    Manifest.permission.BLUETOOTH_SCAN, false);

                            bluetoothConnectPermission = result.getOrDefault(
                                    Manifest.permission.BLUETOOTH_CONNECT, false);
                        }

                        ArrayList<String> permissionToRequest = new ArrayList<>();

                        if (
                            !fineLocationGranted
                            || !coarseLocationGranted
                            || !writeExternalStoragePermission
                            || !bluetoothPermission
                            || !bluetoothAdminPermission
                            || (
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                                && (!bluetoothScanPermission || !bluetoothConnectPermission)
                            )
                        ) {
                            permissionToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION);
                            permissionToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION);
                            permissionToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
                            permissionToRequest.add(Manifest.permission.BLUETOOTH);
                            permissionToRequest.add(Manifest.permission.BLUETOOTH_ADMIN);

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                permissionToRequest.add(Manifest.permission.BLUETOOTH_SCAN);
                                permissionToRequest.add(Manifest.permission.BLUETOOTH_CONNECT);
                            }
                        }

                        if (!permissionToRequest.isEmpty()) {
                            Log.d(TAG, "PERMISSIONS MISSING: " + permissionToRequest);
                            this.demandLocationPermission
                                    .launch((String[]) permissionToRequest.toArray(new String[0]));
                        } else {
                            Log.d(TAG, "PERMISSIONS GRANTED");
                        }
                    }
            );

    public HeartSensorController getHeartSensorController() {
        return heartSensorController;
    }
}