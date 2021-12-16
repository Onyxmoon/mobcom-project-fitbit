package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.track;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.locks.Condition;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingTrackBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.service.LocationService;

public class TrackFragment extends Fragment {

    private TrackViewModel trackViewModel;
    private FragmentTrackingTrackBinding binding;
    private LocationService locationService;
    private Timer refreshTimer = new Timer();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        trackViewModel =
                new ViewModelProvider(this).get(TrackViewModel.class);

        binding = FragmentTrackingTrackBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textGallery;
        trackViewModel.getText().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(@Nullable String s) {
                textView.setText(s);
            }
        });
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Bind location service
        Intent locationServiceIntent = new Intent(requireActivity(), LocationService.class);

        requireActivity().bindService(locationServiceIntent,
                locationServiceConnection, Context.BIND_AUTO_CREATE);

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        refreshTimer.cancel();
        requireActivity().unbindService(locationServiceConnection);
    }

    private final ServiceConnection locationServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            LocationService.LocationBinder binder = (LocationService.LocationBinder) iBinder;
            locationService = binder.getService();
            locationService.addPositionFixedListener(TrackFragment.this::onPositionFixed);
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {

        }
    };

    private void onPositionFixed() {
        refreshTimer.scheduleAtFixedRate(trackMainTask, 0, 50);
    }

    private final TimerTask trackMainTask = new TimerTask() {
        @Override
        public void run() {
            Log.d("X", locationService.getCurrentLocation().toString());
        }
    };

}