package de.hsfl.ws2021mobcom.gruppe1.fitapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.ActivityMainBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.NavHeaderMainBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.date.DateInterpreter;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.res.KeyValueArrayHelper;

public class MainActivity extends AppCompatActivity
        implements PreferenceFragmentCompat.OnPreferenceStartFragmentCallback {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    private NavHeaderMainBinding navHeaderMainBinding;
    private SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener;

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
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);


        // Set click listener
        binding.appBarMain.fab.setOnClickListener(this::onFabClick);

        // Reflect preferences
        onSharedPreferenceChangeListener = this::onSharedPreferenceChanged;
        PreferenceManager.getDefaultSharedPreferences(this)
                .registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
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
                setNavHeaderContent(); break;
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

    // TODO
    private void onFabClick(View view) {
        Snackbar.make(view, "TODO: Feature not implemented, yet.", Snackbar.LENGTH_LONG)
                .setAction("Action", null).show();
    }

    public ActivityMainBinding getBinding() {
        return binding;
    }
}