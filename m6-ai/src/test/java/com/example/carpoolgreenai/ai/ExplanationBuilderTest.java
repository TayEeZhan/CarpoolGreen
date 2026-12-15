package com.example.carpoolgreenai.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.carpoolgreenai.data.model.DriverTrip;
import com.example.carpoolgreenai.data.model.SearchLog;
import com.example.carpoolgreenai.data.model.Suggestion;
import com.example.carpoolgreenai.util.CsvLoader;

import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;

public class ExplanationBuilderTest {
    private static final String SEED = "../seed/";
    private static List<SearchLog> logs;
    private static List<DriverTrip> trips;

    @BeforeClass
    public static void load() throws Exception {
        logs = CsvLoader.loadSearchLogs(SEED + "passenger_history.csv");
        trips = CsvLoader.loadDriverTrips(SEED + "drivers_trips.csv");
    }

    private Suggestion topFor(String uid) {
        return new DriverMatcher().match(uid, new PatternLearner().learn(uid, logs), trips).get(0);
    }

    @Test
    public void formatsTime() {
        assertEquals("7:35", ExplanationBuilder.formatTime(455));
        assertEquals("17:00", ExplanationBuilder.formatTime(1020));
        assertEquals("8:05", ExplanationBuilder.formatTime(485));
        assertEquals("Error", ExplanationBuilder.formatTime(-5));      // bad data
        assertEquals("Error", ExplanationBuilder.formatTime(1440));    // 24:00 is not a valid time
    }

    @Test
    public void badDayShowsError() {
        assertEquals("Fri", ExplanationBuilder.dayName(5));
        assertEquals("Error", ExplanationBuilder.dayName(0));
        assertEquals("Error", ExplanationBuilder.dayName(9));
    }

    @Test
    public void p01ExplanationMentionsDriverDaysAndTimes() {
        String text = topFor("P01").getExplanation();
        System.out.println(text);
        assertTrue(text.startsWith("Aina drives"));
        assertTrue(text.contains("Pacific Star → FSKTM at 7:35"));
        assertTrue(text.contains("FSKTM → Pacific Star at 17:00"));
        assertTrue(text.contains("on Mon, Tue, Wed"));
        assertTrue(text.contains("6x/week"));
    }

    @Test
    public void p01Co2UsesFormula() {
        // 6 rides/week × 8 km × 0.171 kg/km × 4 weeks = 32.832 kg
        assertEquals(32.832, ExplanationBuilder.co2SavedPerMonthKg(topFor("P01")), 0.001);
        assertTrue(topFor("P01").getExplanation().contains("32.8 kg CO2 a month"));
    }

    @Test
    public void everySuggestionHasAnExplanation() {
        for (int i = 1; i <= 21; i++) {
            String uid = String.format("P%02d", i);
            for (Suggestion s : new DriverMatcher().match(uid, new PatternLearner().learn(uid, logs), trips)) {
                assertTrue(uid + " has empty explanation", s.getExplanation().length() > 0);
            }
        }
    }
}
