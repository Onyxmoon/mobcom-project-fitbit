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
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sail.SailViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.subfragment.SubTrackFragment;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sup.StandUpPaddlingViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf.WindsurfViewModel;

public class SailTrackFragment extends SubTrackFragment {

    @Override
    protected TrackingViewModel provideViewModel() {
        return new ViewModelProvider(requireActivity()).get(SailViewModel.class);
    }

}