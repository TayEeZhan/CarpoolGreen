package com.example.carpoolgreenai.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.carpoolgreenai.data.model.DriverTrip;
import com.example.carpoolgreenai.data.model.SearchLog;
import com.example.carpoolgreenai.data.model.Suggestion;
import com.example.carpoolgreenai.util.FirestoreSeedLoader;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/** Runs M6 on the team's Firestore mock data (database/seed_data.json). */
public class FirestoreSeedTest {
    private static final String SEED_JSON = "../database/seed_data.json";
    private static final String PASSENGER = "uid_passenger_01";

    private List<SearchLog> logs;
    private List<DriverTrip> trips;
    private final PatternLearner learner = new PatternLearner();
    private final DriverMatcher matcher = new DriverMatcher();

    @Before
    public void load() throws Exception {
        FirestoreSeedLoader db = new FirestoreSeedLoader(SEED_JSON);
        logs = new ArrayList<>(db.searchLogs());
        trips = db.trips();
    }

    private List<Suggestion> suggest(String uid) {
        return matcher.match(uid, learner.learn(uid, logs), trips);
    }

    private SearchLog log(String uid, String origin, String dest, int day, int departMin) {
        return new SearchLog(uid, "", "search", "TO_CAMPUS", origin, dest, "", day, departMin);
    }

    @Test
    public void loadsMockData() {
        assertEquals(3, logs.size());
        assertEquals(2, trips.size());
        assertEquals("TO_CAMPUS", logs.get(0).getDirection());       // derived from zone types
        assertEquals(68.0 / 14, trips.get(0).getRatingAvg(), 0.001);  // ratingSum / ratingCount
    }

    @Test
    public void threeLogsOnDifferentDaysGiveNoSuggestion() {
        // Mon, Tue, Wed seen once each: below the "at least 2 times" rule.
        assertEquals(0, learner.learn(PASSENGER, logs).size());
        assertTrue(suggest(PASSENGER).isEmpty());
    }

    @Test
    public void secondWeekOfSearchesSuggestsAina() {
        logs.add(log(PASSENGER, "pj_sec17", "fsktm", 1, 482));
        logs.add(log(PASSENGER, "pj_sec17", "fsktm", 2, 478));
        logs.add(log(PASSENGER, "pj_sec17", "fsktm", 3, 490));

        List<Suggestion> s = suggest(PASSENGER);
        assertEquals(1, s.size());
        assertEquals("uid_driver_01", s.get(0).getDriverUid());
        assertEquals(3, s.get(0).getMatchedDays().size());

        String text = s.get(0).getExplanation();
        System.out.println(text);
        assertTrue(text.contains("Petaling Jaya Section 17 →"));       // real zone name, not the id
        // 3 rides/week × 5.2 km × 0.171 kg/km × 4 weeks = 10.67 kg
        assertTrue(text.contains("10.7 kg CO2"));
    }

    @Test
    public void fridayTripDoesNotCrash() {
        // Marcus (trip_02) drives Bangsar -> KK12 on Mon, Wed, Fri at 8:30.
        String uid = "test_friday";
        logs.add(log(uid, "bangsar", "kk12", 5, 510));
        logs.add(log(uid, "bangsar", "kk12", 5, 515));
        logs.add(log(uid, "bangsar", "kk12", 1, 505));
        logs.add(log(uid, "bangsar", "kk12", 1, 510));

        List<Suggestion> s = suggest(uid);
        assertEquals("uid_driver_02", s.get(0).getDriverUid());
        assertTrue(s.get(0).getExplanation().contains("on Mon, Fri"));
    }
}
