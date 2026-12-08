package com.example.carpoolgreenai.util;

import com.example.carpoolgreenai.data.model.DriverTrip;
import com.example.carpoolgreenai.data.model.SearchLog;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the seed CSV files into model objects.
 * The String versions read a file on the PC (unit tests);
 * the Reader versions work on a phone too (e.g. from assets).
 */
public class CsvLoader {

    /** Reads passenger_history.csv from a file path used by unit tests. */
    public static List<SearchLog> loadSearchLogs(String path) throws IOException {
        return loadSearchLogs(new FileReader(path));
    }

    /** Reads passenger_history.csv from any Reader. */
    public static List<SearchLog> loadSearchLogs(Reader source) throws IOException {
        List<SearchLog> logs = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(source)) {
            reader.readLine(); // skip the header row
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] c = line.split(",");
                logs.add(new SearchLog(
                        c[0].trim(),// passengerUid
                        c[1].trim(),// name
                        c[2].trim(),// source
                        c[3].trim(),// direction
                        c[4].trim(),// originZoneId
                        c[5].trim(),// destZoneId
                        c[6].trim(),// date
                        Integer.parseInt(c[7].trim()),// dayOfWeek
                        Integer.parseInt(c[8].trim())// departMin
                ));
            }
        }
        return logs;
    }

    /** Reads drivers_trips.csv from a file path used by unit tests. */
    public static List<DriverTrip> loadDriverTrips(String path) throws IOException {
        return loadDriverTrips(new FileReader(path));
    }

    /** Reads drivers_trips.csv from any Reader . */
    public static List<DriverTrip> loadDriverTrips(Reader source) throws IOException {
        List<DriverTrip> trips = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(source)) {
            reader.readLine(); // skip the header row
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] c = line.split(",");
                trips.add(new DriverTrip(
                        c[0].trim(),                         // tripId
                        c[1].trim(),                         // driverUid
                        c[2].trim(),                         // name
                        c[3].trim(),                         // direction
                        c[4].trim(),                         // originZoneId
                        c[5].trim(),                         // destZoneId
                        Integer.parseInt(c[6].trim()),       // departMin
                        parseDays(c[7].trim()),              // repeatDays
                        Integer.parseInt(c[8].trim()),       // passengerSeats
                        Double.parseDouble(c[9].trim())      // ratingAvg
                ));
            }
        }
        return trips;
    }

    private static List<Integer> parseDays(String text) {
        List<Integer> days = new ArrayList<>();
        for (String part : text.split("\\|")) {
            days.add(Integer.parseInt(part.trim()));
        }
        return days;
    }
}