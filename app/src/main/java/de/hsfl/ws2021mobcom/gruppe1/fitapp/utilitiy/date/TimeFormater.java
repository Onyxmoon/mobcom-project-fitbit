package de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.date;

import android.annotation.SuppressLint;

import java.time.Duration;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TimeFormater {

    private TimeFormater() {
        // Library class no construction
        throw new UnsupportedOperationException();
    }

    @SuppressLint("DefaultLocale")
    public static String EpochMilliToMilitaryTime(long millis) {
        long HH = TimeUnit.MILLISECONDS.toHours(millis);
        long MM = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
        long SS = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;

        return String.format("%02d:%02d:%02d", HH, MM, SS);
    }
}
