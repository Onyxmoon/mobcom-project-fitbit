package de.hsfl.ws2021mobcom.gruppe1.fitapp.ui.settings.prefs.custom;

import android.content.Context;
import android.content.res.TypedArray;
import android.text.TextUtils;
import android.util.AttributeSet;

import androidx.preference.DialogPreference;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;

/**
 * A dialog preference that shown calendar in the dialog.
 *
 * Saves a string value.
 */
public class DatePreference extends DialogPreference {

    private String mDateValue;
    private Date mDate;

    public DatePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected Object onGetDefaultValue(TypedArray a, int index) {
        return a.getString(index);
    }

    @Override
    protected void onSetInitialValue(Object defaultValue) {
        DateFormat df = new SimpleDateFormat("EEE MMM dd kk:mm:ss z yyyy", Locale.ENGLISH);
        if (defaultValue != null) {
            try {
                setDate((Date)Objects.requireNonNull(df.parse((String) defaultValue)));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        } else {
            try {
                setDate((Date)Objects.requireNonNull(df.parse((getPersistedString(mDateValue)))));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Gets the date as a string from the current data storage.
     *
     * @return string representation of the date.
     */
    public String getDateString() {
        return mDateValue;
    }

    /**
     * Gets the date as a date from the current data storage.
     *
     * @return string representation of the date.
     */
    public Date getDate() {
        return mDate;
    }

    /**
     * Saves the date as a string in the current data storage.
     *
     * @param date string representation of the date to save.
     */
    public void setDate(Date date) {
        final boolean wasBlocking = shouldDisableDependents();

        mDate = date;

        mDateValue = date.toString();

        persistString(mDateValue);

        DateFormat dateFormat = android.text.format.DateFormat.getMediumDateFormat(getContext());

        setSummary(dateFormat.format(date));

        final boolean isBlocking = shouldDisableDependents();
        if (isBlocking != wasBlocking) {
            notifyDependencyChange(isBlocking);
        }

        notifyChanged();
    }

    /**
     * A simple {@link androidx.preference.Preference.SummaryProvider} implementation for an
     * {@link DatePreference}. If no value has been set, the summary displayed will be 'Not
     * set', otherwise the summary displayed will be the value set for this preference.
     */
    public static final class SimpleSummaryProvider implements SummaryProvider<DatePreference> {

        private static SimpleSummaryProvider sSimpleSummaryProvider;

        private SimpleSummaryProvider() {}

        /**
         * Retrieve a singleton instance of this simple
         * {@link androidx.preference.Preference.SummaryProvider} implementation.
         *
         * @return a singleton instance of this simple
         * {@link androidx.preference.Preference.SummaryProvider} implementation
         */
        public static SimpleSummaryProvider getInstance() {
            if (sSimpleSummaryProvider == null) {
                sSimpleSummaryProvider = new SimpleSummaryProvider();
            }
            return sSimpleSummaryProvider;
        }

        @Override
        public CharSequence provideSummary(DatePreference preference) {
            if (TextUtils.isEmpty(preference.getDateString())) {
                return (preference.getContext().getString(R.string.not_set));
            } else {
                return preference.getDateString();
            }
        }
    }
}
