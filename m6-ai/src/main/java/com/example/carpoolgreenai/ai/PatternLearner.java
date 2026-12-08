package com.example.carpoolgreenai.ai;

import com.example.carpoolgreenai.data.model.SearchLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Learns a passenger's regular commute patterns from their search/booking history.
 * Rule (spec 7.7): same origin, destination, direction and weekday,
 * departure within +/-15 minutes, seen at least 2 times.
 */
public class PatternLearner {

    public static final int TIME_WINDOW_MIN = 15;
    public static final int MIN_OCCURRENCES = 2;

    public List<Pattern> learn(String passengerUid, List<SearchLog> allLogs) {
        // 1. Group this passenger's logs by route + direction + weekday.
        Map<String, List<SearchLog>> groups = new LinkedHashMap<>();
        for (SearchLog log : allLogs) {
            if (!log.getPassengerUid().equals(passengerUid)) continue;
            String key = log.getDirection() + "|" + log.getOriginZoneId() + "|"
                    + log.getDestZoneId() + "|" + log.getDayOfWeek();
            if (!groups.containsKey(key)) groups.put(key, new ArrayList<>());
            groups.get(key).add(log);
        }

        List<Pattern> patterns = new ArrayList<>();
        for (List<SearchLog> group : groups.values()) {
            // 2. Sort the departure times so close times sit next to each other.
            List<Integer> times = new ArrayList<>();
            for (SearchLog log : group) times.add(log.getDepartMin());
            Collections.sort(times);

            // 3. Split into clusters: a time joins the cluster if it is within
            //    TIME_WINDOW_MIN of the cluster's FIRST (earliest) time.
            List<Integer> cluster = new ArrayList<>();
            for (int t : times) {
                if (!cluster.isEmpty() && t - cluster.get(0) > TIME_WINDOW_MIN) {
                    addIfRegular(patterns, group.get(0), cluster);
                    cluster = new ArrayList<>();
                }
                cluster.add(t);
            }
            addIfRegular(patterns, group.get(0), cluster);
        }
        return patterns;
    }

    // 4. Keep a cluster only if it happened at least MIN_OCCURRENCES times.
    private void addIfRegular(List<Pattern> out, SearchLog sample, List<Integer> cluster) {
        if (cluster.size() < MIN_OCCURRENCES) return;
        out.add(new Pattern(sample.getPassengerUid(), sample.getDirection(),
                sample.getOriginZoneId(), sample.getDestZoneId(), sample.getDayOfWeek(),
                median(cluster), cluster.size()));
    }

    // 5. Median of a sorted list; for an even count, average the two middle values.
    static int median(List<Integer> sorted) {
        int n = sorted.size();
        if (n % 2 == 1) return sorted.get(n / 2);
        return (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2;
    }
}