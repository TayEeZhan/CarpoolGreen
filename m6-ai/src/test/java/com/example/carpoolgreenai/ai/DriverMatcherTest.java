package com.example.carpoolgreenai.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.carpoolgreenai.data.model.DriverTrip;
import com.example.carpoolgreenai.data.model.SearchLog;
import com.example.carpoolgreenai.data.model.Suggestion;
import com.example.carpoolgreenai.util.CsvLoader;

import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class DriverMatcherTest {
    private static final String SEED = "../seed/";
    private static List<SearchLog> logs;
    private static List<DriverTrip> trips;

    private final PatternLearner learner = new PatternLearner();
    private final DriverMatcher matcher = new DriverMatcher();

    @BeforeClass
    public static void load() throws Exception {
        logs = CsvLoader.loadSearchLogs(SEED + "passenger_history.csv");
        trips = CsvLoader.loadDriverTrips(SEED + "drivers_trips.csv");
    }

    //learn this passenger's patterns, then match drivers.
    private List<Suggestion> suggestFor(String uid) {
        return matcher.match(uid, learner.learn(uid, logs), trips);
    }

    //the top driver's ID, or "NONE" if there is no suggestion.
    private String topDriver(String uid) {
        List<Suggestion> s = suggestFor(uid);
        return s.isEmpty() ? "NONE" : s.get(0).getDriverUid();
    }

    @Test
    public void allPassengersMatchAnswerKey() throws Exception {
        List<String> lines = Files.readAllLines(Paths.get(SEED + "expected_matches.csv"));
        assertEquals(21, lines.size() - 1);                   // 21 passengers, skip header

        List<String> wrong = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String[] cols = lines.get(i).split(",", 3);       // passengerUid, expectedTopDriver, why
            String uid = cols[0];
            String expected = cols[1];
            String actual = topDriver(uid);
            if (!expected.equals(actual)) {
                wrong.add(uid + " expected " + expected + " but got " + actual);
            }
        }
        assertTrue("Wrong matches: " + wrong, wrong.isEmpty());
    }

    @Test
    public void tieOnDaysIsBrokenByRating() {
        // P09: Farid (D05, 4.6) and Amir (D06, 4.4) both match 2 days.
        List<Suggestion> s = suggestFor("P09");
        assertEquals("D05", s.get(0).getDriverUid());
        assertEquals("D06", s.get(1).getDriverUid());
    }

    @Test
    public void morningAndReturnOnSameDayCountOnce() {
        // P01 rides with Aina both ways Mon-Wed: 6 trips matched, but only 3 distinct days.
        Suggestion top = suggestFor("P01").get(0);
        assertEquals(3, top.getMatchedDays().size());
        assertEquals(2, top.getMatchedTrips().size());       // T01 (morning) + T12 (return)
    }

    @Test
    public void oneRegularDayIsNotEnough() {
        assertTrue(suggestFor("P14").isEmpty());
    }
}