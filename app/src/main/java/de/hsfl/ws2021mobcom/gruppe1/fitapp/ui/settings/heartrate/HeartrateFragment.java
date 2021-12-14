package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.settings.heartrate;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentSettingsHeartrateBinding;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentTrackingCardioBinding;

public class HeartrateFragment extends Fragment {

    private HeartrateViewModel heartrateViewModel;
    private FragmentSettingsHeartrateBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        heartrateViewModel =
                new ViewModelProvider(this).get(HeartrateViewModel.class);

        binding = FragmentSettingsHeartrateBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textGallery;
        heartrateViewModel.getText().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(@Nullable String s) {
                textView.setText(s);
            }
        });
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}