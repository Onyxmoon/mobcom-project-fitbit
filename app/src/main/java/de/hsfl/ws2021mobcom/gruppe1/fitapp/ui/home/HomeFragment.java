package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.home;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private HomeViewModel homeViewModel;
    private FragmentHomeBinding binding;
    private SharedPreferences sharedPreferences;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(requireContext());
        initializeViewContent();

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        binding.setViewModel(homeViewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());

        return binding.getRoot();
    }

    private void initializeViewContent() {
        if(sharedPreferences.contains("preferences_profile_name")) {
            homeViewModel.setGreetings(getString(R.string.home_greetingWithName,
                    sharedPreferences.getString("preferences_profile_name", "")
                            .split(" ")[0]));
        } else {
            homeViewModel.setGreetings(getString(R.string.home_greeting));
        }

        homeViewModel.setExerciseCount(String
                .valueOf(sharedPreferences.getInt("tracking_count", 0)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}