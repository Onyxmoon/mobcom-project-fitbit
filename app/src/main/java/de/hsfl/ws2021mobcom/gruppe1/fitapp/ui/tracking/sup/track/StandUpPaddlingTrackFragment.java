package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sup.track;

import androidx.lifecycle.ViewModelProvider;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.TrackingViewModel;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.subfragment.SubTrackFragment;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.tracking.sup.StandUpPaddlingViewModel;

public class StandUpPaddlingTrackFragment extends SubTrackFragment {

    @Override
    protected TrackingViewModel provideViewModel() {
        return new ViewModelProvider(requireActivity()).get(StandUpPaddlingViewModel.class);
    }

}