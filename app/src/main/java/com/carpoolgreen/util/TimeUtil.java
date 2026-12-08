package com.carpoolgreen.util;

import java.util.Locale;

/**
 * Helpers for converting between clock times and minutes after midnight.
 */
public final class TimeUtil {

    private static final int MINUTES_PER_HOUR = 60;

    private TimeUtil() {
        // Utility class: prevent instantiation.
    }

    /**
     * Converts an hour and minute to minutes after midnight.
     *
     * @param hour   hour of day (0 to 23)
     * @param minute minute of hour (0 to 59)
     * @return minutes after midnight
     * @throws IllegalArgumentException if the hour or minute is out of range
     */
    public static int toDepartMin(int hour, int minute) {
        if (hour < 0 || hour > 23) {
            throw new IllegalArgumentException("hour must be between 0 and 23");
        }
        if (minute < 0 || minute > 59) {
            throw new IllegalArgumentException("minute must be between 0 and 59");
        }
        return hour * MINUTES_PER_HOUR + minute;
    }

    /**
     * Formats minutes after midnight as a zero-padded 24-hour time, for example {@code 07:40}.
     *
     * @param departMin minutes after midnight
     * @return the formatted time
     */
    public static String formatDepartMin(int departMin) {
        if (departMin < 0 || departMin >= 24 * MINUTES_PER_HOUR) {
            throw new IllegalArgumentException("departMin must be between 0 and 1439");
        }
        int hour = departMin / MINUTES_PER_HOUR;
        int minute = departMin % MINUTES_PER_HOUR;
        return String.format(Locale.US, "%02d:%02d", hour, minute);
    }
}
