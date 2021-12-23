package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf.track;

import androidx.lifecycle.ViewModelProvider;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.subfragment.SubTrackFragment;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.windsurf.WindsurfViewModel;

public class WindsurfTrackFragment extends SubTrackFragment {

    @Override
    protected TrackingViewModel provideViewModel() {
        return new ViewModelProvider(requireActivity()).get(WindsurfViewModel.class);
    }
}