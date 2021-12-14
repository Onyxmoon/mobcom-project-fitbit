package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.bikerun.cardio;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingCardioBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.bikerun.BikeRunViewModel;

public class BikeRunCardioFragment extends Fragment {

    private BikeRunViewModel bikeRunViewModel;
    private FragmentTrackingCardioBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        setHasOptionsMenu(true);

        binding = FragmentTrackingCardioBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        bikeRunViewModel = new ViewModelProvider(requireActivity()).get(BikeRunViewModel.class);
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}