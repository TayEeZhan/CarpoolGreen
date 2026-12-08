package com.example.carpoolgreenai.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.carpoolgreenai.data.model.SearchLog;
import com.example.carpoolgreenai.util.CsvLoader;

import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class PatternLearnerTest {
    private static List<SearchLog> logs;
    private final PatternLearner learner = new PatternLearner();

    @BeforeClass
    public static void load() throws Exception {
        logs = CsvLoader.loadSearchLogs("../seed/passenger_history.csv");
    }

    @Test public void p01HasSixPatterns()  { assertEquals(6, learner.learn("P01", logs).size()); }
    @Test public void p14HasOnePattern()   { assertEquals(1, learner.learn("P14", logs).size()); }
    @Test public void p15HasNoPattern()    { assertEquals(0, learner.learn("P15", logs).size()); }
    @Test public void p18HasFourPatterns() { assertEquals(4, learner.learn("P18", logs).size()); }

    @Test public void p01MondayMorningIs735() {
        Pattern first = learner.learn("P01", logs).get(0);   // Mon TO_CAMPUS
        assertEquals(1, first.getDayOfWeek());
        assertEquals(455, first.getTypicalDepartMin());      // 7:35
    }

    @Test public void medianOfEvenListAveragesMiddle() {
        assertEquals(15, PatternLearner.median(java.util.Arrays.asList(10, 12, 18, 30)));
    }

    // Test with a fake trip
    private static SearchLog fakeLog(int departMin) {
        return new SearchLog("T1", "Test", "search", "TO_CAMPUS",
                "pacific_star", "fsktm", "2026-11-09", 1, departMin);
    }

    @Test public void exactly15MinutesApartIsSameGroup() {
        List<Pattern> p = learner.learn("T1", Arrays.asList(fakeLog(450), fakeLog(465)));
        assertEquals(1, p.size());
        assertEquals(2, p.get(0).getCount());
    }

    @Test public void sixteenMinutesApartIsSplit() {
        List<Pattern> p = learner.learn("T1", Arrays.asList(fakeLog(450), fakeLog(466)));
        assertEquals(0, p.size());
    }

    @Test public void unknownPassengerHasNoPattern() {
        assertEquals(0, learner.learn("P99", logs).size());
    }

    @Test public void everyPatternIsSeenAtLeastTwice() {
        for (int i = 1; i <= 21; i++) {
            String uid = String.format("P%02d", i);
            for (Pattern p : learner.learn(uid, logs)) {
                assertTrue(uid + " has a pattern seen only once", p.getCount() >= 2);
            }
        }
    }
}