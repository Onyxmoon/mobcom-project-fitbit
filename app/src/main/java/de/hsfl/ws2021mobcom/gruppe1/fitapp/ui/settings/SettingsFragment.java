package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.settings;

import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuInflater;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import java.util.Objects;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.MainActivity;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.settings.prefs.custom.DatePreference;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.settings.prefs.custom.DatePreferenceDialogFragment;

public class SettingsFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        this.setPreferencesFromResource(R.xml.main_preferences, rootKey);

        EditTextPreference preferencesProfileHeight =
                Objects.requireNonNull(getPreferenceManager().
                        findPreference("preferences_profile_height"));

        EditTextPreference preferencesProfileWeight =
                Objects.requireNonNull(getPreferenceManager().
                        findPreference("preferences_profile_weight"));

        preferencesProfileHeight.setOnBindEditTextListener(this::onBindEditTextNumeric);
        preferencesProfileWeight.setOnBindEditTextListener(this::onBindEditTextDecimal);
    }

    @Override
    public void onDisplayPreferenceDialog(Preference preference) {
        if (preference instanceof DatePreference) {
            final DialogFragment f;
            f = DatePreferenceDialogFragment.newInstance(preference.getKey());
            f.setTargetFragment(this, 0);
            f.show(getParentFragmentManager(), null);
        } else {
            super.onDisplayPreferenceDialog(preference);
        }
    }


    private void onBindEditTextDecimal(@NonNull EditText editText) {
        editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
    }

    private void onBindEditTextNumeric(@NonNull EditText editText) {
        editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
    }
}