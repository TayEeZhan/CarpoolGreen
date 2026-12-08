package com.example.carpoolgreenai.ai;

import com.example.carpoolgreenai.data.model.DriverTrip;
import com.example.carpoolgreenai.data.model.Suggestion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Builds the "why this match" text (FR6.2) from a template.
 * Every number comes from code; no LLM and no personal data are needed.
 */
public class ExplanationBuilder {

    //replace with SI Juntian's factor (with a cited source).
    public static final double KG_CO2_PER_KM = 0.17;
    public static final int WEEKS_PER_MONTH = 4;

    private static final String[] DAY_NAMES = {"", "Mon", "Tue", "Wed", "Thu"};

    private static final Map<String, String> ZONE_NAMES = new HashMap<>();
    //one-way km from each home zone to FSKTM. Need replace with real distances.
    private static final Map<String, Double> ZONE_KM = new HashMap<>();

    static {
        ZONE_NAMES.put("pacific_star", "Pacific Star");
        ZONE_NAMES.put("ryan_miho", "Ryan & Miho");
        ZONE_NAMES.put("southlink_southview", "SouthLink & SouthView");
        ZONE_NAMES.put("on_campus", "On-campus dormitory");
        ZONE_NAMES.put("kl_gateway", "KL Gateway Residence");
        ZONE_NAMES.put("fsktm", "FSKTM");

        ZONE_KM.put("pacific_star", 8.0);
        ZONE_KM.put("ryan_miho", 8.0);
        ZONE_KM.put("southlink_southview", 8.0);
        ZONE_KM.put("on_campus", 8.0);
        ZONE_KM.put("kl_gateway", 8.0);
    }

    public static String build(Suggestion s) {
        // Which trips: "Pacific Star → FSKTM at 7:35 and FSKTM → Pacific Star at 17:00"
        List<String> tripTexts = new ArrayList<>();
        for (DriverTrip t : s.getMatchedTrips()) {
            tripTexts.add(zoneName(t.getOriginZoneId()) + " → " + zoneName(t.getDestZoneId())
                    + " at " + formatTime(t.getDepartMin()));
        }

        // Which days: "Mon, Tue, Wed"
        List<String> dayTexts = new ArrayList<>();
        for (int d : s.getMatchedDays()) dayTexts.add(DAY_NAMES[d]);

        // CO2 saved per month
        double kg = co2SavedPerMonthKg(s);

        return s.getDriverName() + " drives " + String.join(" and ", tripTexts)
                + " on " + String.join(", ", dayTexts) + ", like you. "
                + "Carpooling " + s.getRidesPerWeek() + "x/week saves about "
                + String.format(Locale.US, "%.1f", kg) + " kg CO2 a month.";
    }

    /** co2 = rides/week × km per ride × kgCO2PerKm × weeks/month (1 passenger per ride). */
    public static double co2SavedPerMonthKg(Suggestion s) {
        double kmPerRide = homeZoneKm(s.getMatchedTrips().get(0));
        return s.getRidesPerWeek() * kmPerRide * KG_CO2_PER_KM * WEEKS_PER_MONTH;
    }

    // The home end of a trip is whichever end is not FSKTM.
    private static double homeZoneKm(DriverTrip t) {
        String home = t.getOriginZoneId().equals("fsktm") ? t.getDestZoneId() : t.getOriginZoneId();
        Double km = ZONE_KM.get(home);
        return km == null ? 0.0 : km;
    }

    private static String zoneName(String zoneId) {
        String name = ZONE_NAMES.get(zoneId);
        return name == null ? zoneId : name;
    }

    // 455 -> "7:35", 1020 -> "17:00"
    static String formatTime(int departMin) {
        return (departMin / 60) + ":" + String.format(Locale.US, "%02d", departMin % 60);
    }
}