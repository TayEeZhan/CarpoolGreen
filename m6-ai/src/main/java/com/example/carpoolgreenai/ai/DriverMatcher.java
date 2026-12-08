package com.example.carpoolgreenai.ai;

import com.example.carpoolgreenai.data.model.DriverTrip;
import com.example.carpoolgreenai.data.model.Suggestion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Finds drivers whose regular trips fit a passenger's learned patterns (spec 7.7). */
public class DriverMatcher {

    public static final int TIME_WINDOW_MIN = 15;
    public static final int MIN_MATCHED_DAYS = 2;

    public List<Suggestion> match(String passengerUid, List<Pattern> patterns, List<DriverTrip> trips) {
        // One driver can have several trips (e.g. morning + return)
        Map<String, Suggestion> byDriver = new LinkedHashMap<>();

        for (DriverTrip trip : trips) {
            if (trip.getPassengerSeats() <= 0) continue;          // full car: skip
            for (Pattern p : patterns) {
                if (!tripMatchesPattern(trip, p)) continue;
                Suggestion s = byDriver.get(trip.getDriverUid());
                if (s == null) {
                    s = new Suggestion(passengerUid, trip.getDriverUid(), trip.getName(), trip.getRatingAvg());
                    byDriver.put(trip.getDriverUid(), s);
                }
                s.addMatch(trip, p.getDayOfWeek());
            }
        }

        // Keep only drivers who cover at least MIN_MATCHED_DAYS different days.
        List<Suggestion> result = new ArrayList<>();
        for (Suggestion s : byDriver.values()) {
            if (s.getMatchedDays().size() >= MIN_MATCHED_DAYS) result.add(s);
        }

        // Most matched days first. If tied, higher driver rating first.
        result.sort((a, b) -> {
            int byDays = Integer.compare(b.getMatchedDays().size(), a.getMatchedDays().size());
            if (byDays != 0) return byDays;
            return Double.compare(b.getDriverRating(), a.getDriverRating());
        });
        for (Suggestion s : result) s.setExplanation(ExplanationBuilder.build(s));
        return result;
    }

    // A trip fits a pattern only if ALL 5 rules hold.
    boolean tripMatchesPattern(DriverTrip trip, Pattern p) {
        return trip.getDirection().equals(p.getDirection())                       // same direction
                && trip.getOriginZoneId().equals(p.getOriginZoneId())             // same origin
                && trip.getDestZoneId().equals(p.getDestZoneId())                 // same destination
                && trip.getRepeatDays().contains(p.getDayOfWeek())                // driver drives that day
                && Math.abs(trip.getDepartMin() - p.getTypicalDepartMin()) <= TIME_WINDOW_MIN; // within 15 min
    }
}