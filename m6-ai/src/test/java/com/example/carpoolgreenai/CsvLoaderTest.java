package com.example.carpoolgreenai;

import static org.junit.Assert.assertEquals;

import com.example.carpoolgreenai.data.model.DriverTrip;
import com.example.carpoolgreenai.data.model.SearchLog;
import com.example.carpoolgreenai.util.CsvLoader;

import org.junit.Test;

import java.util.List;

public class CsvLoaderTest {

    // Unit tests run inside the "app" folder, so the seed folder is one level up.
    private static final String SEED = "../seed/";

    @Test
    public void loadsAllSearchLogs() throws Exception {
        List<SearchLog> logs = CsvLoader.loadSearchLogs(SEED + "passenger_history.csv");
        assertEquals(308, logs.size());
    }

    @Test
    public void loadsAllDriverTrips() throws Exception {
        List<DriverTrip> trips = CsvLoader.loadDriverTrips(SEED + "drivers_trips.csv");
        assertEquals(17, trips.size());
    }

    @Test
    public void parsesRepeatDays() throws Exception {
        List<DriverTrip> trips = CsvLoader.loadDriverTrips(SEED + "drivers_trips.csv");
        // T01 (Aina) repeats Mon, Tue, Wed
        assertEquals(3, trips.get(0).getRepeatDays().size());
        assertEquals(Integer.valueOf(1), trips.get(0).getRepeatDays().get(0));
    }
}
