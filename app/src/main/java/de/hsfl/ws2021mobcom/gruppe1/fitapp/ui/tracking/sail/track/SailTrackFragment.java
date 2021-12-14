package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sail.track;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingTrackBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sail.SailViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf.WindsurfViewModel;

public class SailTrackFragment extends Fragment {

    private SailViewModel sailViewModel;
    private FragmentTrackingTrackBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentTrackingTrackBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sailViewModel = new ViewModelProvider(requireActivity()).get(SailViewModel.class);
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}