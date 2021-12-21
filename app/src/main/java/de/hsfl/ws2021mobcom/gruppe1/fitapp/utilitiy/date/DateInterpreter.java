package de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.date;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public final class DateInterpreter {

    private static final DateFormat df =
            new SimpleDateFormat("EEE MMM dd kk:mm:ss z yyyy", Locale.ENGLISH);;

    private DateInterpreter() {
        // Library class no construction
        throw new UnsupportedOperationException();
    }

    public static int dateStringToAge(String date) {
        int age = 0;
        try {
            Date birthdate = df.parse(date);
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                Instant instant = Objects.requireNonNull(birthdate).toInstant();
                ZonedDateTime zone = instant.atZone(ZoneId.systemDefault());
                LocalDate givenDate = zone.toLocalDate();
                age = Period.between(givenDate, LocalDate.now()).getYears();
            } else {
                Calendar currentDate = Calendar.getInstance();
                Calendar givenDate = Calendar.getInstance();
                givenDate.setTime(Objects.requireNonNull(birthdate));
                age = currentDate.get(Calendar.YEAR) - givenDate.get(Calendar.YEAR);
                if (currentDate.get(Calendar.DAY_OF_YEAR) < givenDate.get(Calendar.DAY_OF_YEAR)){
                    age--;
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return age;
    }
}
