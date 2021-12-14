package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf.track;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingTrackBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.bikerun.BikeRunViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf.WindsurfViewModel;

public class WindsurfTrackFragment extends Fragment {

    private WindsurfViewModel windsurfViewModel;
    private FragmentTrackingTrackBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentTrackingTrackBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        windsurfViewModel = new ViewModelProvider(requireActivity()).get(WindsurfViewModel.class);
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}