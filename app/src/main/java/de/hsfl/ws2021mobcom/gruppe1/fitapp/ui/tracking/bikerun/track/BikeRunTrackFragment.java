package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.bikerun.track;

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
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.bikerun.BikeRunViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.subfragment.SubTrackFragment;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sup.StandUpPaddlingViewModel;

public class BikeRunTrackFragment extends SubTrackFragment {

    @Override
    protected TrackingViewModel provideViewModel() {
        return new ViewModelProvider(requireActivity()).get(BikeRunViewModel.class);
    }

}