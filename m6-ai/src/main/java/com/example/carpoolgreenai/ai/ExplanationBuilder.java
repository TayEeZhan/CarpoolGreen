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

    // UK DEFRA 2024, average petrol car (team database: emissionFactors.car).
    public static final double KG_CO2_PER_KM = 0.171;
    public static final int WEEKS_PER_MONTH = 4;

    private static final String[] DAY_NAMES = {"", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    private static final Map<String, String> ZONE_NAMES = new HashMap<>();
    //one-way km from each home zone to FSKTM. Real value from database zoneDistances.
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

    /** Add or update a zone from the database: display name and one-way km to campus (0 if unknown). */
    public static void setZone(String zoneId, String name, double kmToCampus) {
        ZONE_NAMES.put(zoneId, name);
        if (kmToCampus > 0) ZONE_KM.put(zoneId, kmToCampus);
    }

    /** 1 = Mon ... 7 = Sun; anything else is shown as "Error" instead of crashing. */
    public static String dayName(int dayOfWeek) {
        return (dayOfWeek >= 1 && dayOfWeek < DAY_NAMES.length) ? DAY_NAMES[dayOfWeek] : "Error";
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
        for (int d : s.getMatchedDays()) dayTexts.add(dayName(d));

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
    // A time outside 0:00-23:59 is shown as "Error" instead of a wrong time.
    static String formatTime(int departMin) {
        if (departMin < 0 || departMin >= 24 * 60) return "Error";
        return (departMin / 60) + ":" + String.format(Locale.US, "%02d", departMin % 60);
    }
}