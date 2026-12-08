package com.carpoolgreen.util;

import com.carpoolgreen.data.model.Trip;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validates a trip before it is saved to Firestore.
 */
public final class TripValidator {

    private static final Pattern ISO_DATE_PATTERN = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
    private static final int MINUTES_PER_DAY = 1440;

    private TripValidator() {
        // Utility class: prevent instantiation.
    }

    /**
     * Validates a trip and returns every rule that it breaks.
     *
     * @param trip          trip to validate
     * @param campusZoneIds zone IDs that count as campus
     * @param todayIso      today's date in YYYY-MM-DD format
     * @param nowMin        current time as minutes after midnight
     * @return an empty list when the trip is valid, otherwise one message per broken rule
     */
    public static List<String> validate(Trip trip, Set<String> campusZoneIds, String todayIso, int nowMin) {
        List<String> errors = new ArrayList<>();
        if (trip == null) {
            errors.add("Trip must not be null.");
            return errors;
        }

        String origin = trip.getOriginZoneId();
        String dest = trip.getDestZoneId();
        boolean originSet = isSet(origin);
        boolean destSet = isSet(dest);

        if (!originSet || !destSet) {
            errors.add("Origin and destination must both be set.");
        } else if (origin.equals(dest)) {
            errors.add("Origin and destination must be different.");
        }

        Set<String> zones = campusZoneIds == null
                ? Collections.<String>emptySet()
                : campusZoneIds;
        if (originSet && destSet && !origin.equals(dest)
                && zones.contains(origin) == zones.contains(dest)) {
            errors.add("Exactly one of origin or destination must be on campus.");
        }

        String date = trip.getDate();
        boolean dateValid = isValidIsoDate(date);
        if (!dateValid) {
            errors.add("Date must be a valid YYYY-MM-DD date.");
        } else if (todayIso != null && date.compareTo(todayIso) < 0) {
            errors.add("Date must not be before today.");
        }

        int departMin = trip.getDepartMin();
        if (departMin < 0 || departMin >= MINUTES_PER_DAY) {
            errors.add("Departure time must be between 00:00 and 23:59.");
        } else if (dateValid && date.equals(todayIso) && departMin <= nowMin) {
            errors.add("Departure time must be after the current time for a trip today.");
        }

        int seatsTotal = trip.getSeatsTotal();
        if (seatsTotal < 1 || seatsTotal > CostShareCalculator.MAX_PASSENGER_SEATS) {
            errors.add("Total seats must be between 1 and " + CostShareCalculator.MAX_PASSENGER_SEATS + ".");
        }

        if (!hasValidRepeatDays(trip.getRepeatDays())) {
            errors.add("Repeat days must be between 1 and 7 with no duplicates.");
        }

        return errors;
    }

    private static boolean isSet(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static boolean isValidIsoDate(String value) {
        if (value == null || !ISO_DATE_PATTERN.matcher(value).matches()) {
            return false;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        Date parsed = format.parse(value, position);
        return parsed != null && position.getIndex() == value.length();
    }

    private static boolean hasValidRepeatDays(List<Integer> repeatDays) {
        if (repeatDays == null || repeatDays.isEmpty()) {
            return true;
        }
        Set<Integer> seen = new HashSet<>();
        for (Integer day : repeatDays) {
            if (day == null || day < 1 || day > 7 || !seen.add(day)) {
                return false;
            }
        }
        return true;
    }
}
