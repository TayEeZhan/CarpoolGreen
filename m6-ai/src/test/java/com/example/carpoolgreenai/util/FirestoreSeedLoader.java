package com.example.carpoolgreenai.util;

import com.example.carpoolgreenai.ai.ExplanationBuilder;
import com.example.carpoolgreenai.data.model.DriverTrip;
import com.example.carpoolgreenai.data.model.SearchLog;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Test helper: reads the team's Firestore mock data (database/seed_data.json, by Tan Pei Shing)
 * and converts it into the M6 model classes.
 *
 * Field mapping (database -> M6):
 *   searchLogs.uid          -> SearchLog.passengerUid
 *   (no direction field)    -> derived from zones.type: home -> campus = TO_CAMPUS, else FROM_CAMPUS
 *   trips.driverName        -> DriverTrip.name
 *   trips.seatsLeft         -> DriverTrip.passengerSeats
 *   users.ratingSum / ratingCount of the driver -> DriverTrip.ratingAvg
 *   zones.name, zoneDistances.km -> ExplanationBuilder.setZone(...)
 */
public class FirestoreSeedLoader {

    private final JSONObject root;

    public FirestoreSeedLoader(String path) throws Exception {
        root = new JSONObject(new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8));
        registerZones();
    }

    public List<SearchLog> searchLogs() throws Exception {
        List<SearchLog> logs = new ArrayList<>();
        JSONObject all = root.getJSONObject("searchLogs");
        for (String id : keys(all)) {
            JSONObject s = all.getJSONObject(id);
            String origin = s.getString("originZoneId");
            String dest = s.getString("destZoneId");
            logs.add(new SearchLog(
                    s.getString("uid"), "", "search", direction(origin, dest), origin, dest,
                    s.optString("createdAt", ""), s.getInt("dayOfWeek"), s.getInt("departMin")));
        }
        return logs;
    }

    public List<DriverTrip> trips() throws Exception {
        List<DriverTrip> trips = new ArrayList<>();
        JSONObject all = root.getJSONObject("trips");
        for (String tripId : keys(all)) {
            JSONObject t = all.getJSONObject(tripId);
            if (!"open".equals(t.optString("status", "open"))) continue;
            String origin = t.getString("originZoneId");
            String dest = t.getString("destZoneId");
            List<Integer> days = new ArrayList<>();
            JSONArray arr = t.getJSONArray("repeatDays");
            for (int i = 0; i < arr.length(); i++) days.add(arr.getInt(i));
            trips.add(new DriverTrip(
                    tripId, t.getString("driverUid"), t.getString("driverName"), direction(origin, dest),
                    origin, dest, t.getInt("departMin"), days, t.getInt("seatsLeft"),
                    driverRating(t.getString("driverUid"))));
        }
        return trips;
    }

    // ---- helpers ----

    private String direction(String originZoneId, String destZoneId) throws Exception {
        boolean fromHome = "home".equals(zoneType(originZoneId));
        boolean toCampus = "campus".equals(zoneType(destZoneId));
        return (fromHome && toCampus) ? "TO_CAMPUS" : "FROM_CAMPUS";
    }

    private String zoneType(String zoneId) throws Exception {
        JSONObject zone = root.getJSONObject("zones").optJSONObject(zoneId);
        return zone == null ? "" : zone.optString("type", "");
    }

    private double driverRating(String uid) throws Exception {
        JSONObject user = root.getJSONObject("users").optJSONObject(uid);
        if (user == null || user.optInt("ratingCount", 0) == 0) return 0.0;
        return user.getDouble("ratingSum") / user.getInt("ratingCount");
    }

    // zoneDistances keys look like "pj_sec17_fsktm" (homeZone_campusZone); zone ids can contain "_".
    private void registerZones() throws Exception {
        JSONObject zones = root.getJSONObject("zones");
        JSONObject dist = root.optJSONObject("zoneDistances");
        for (String id : keys(zones)) {
            double km = 0;
            if (dist != null) {
                for (String other : keys(zones)) {
                    JSONObject d = dist.optJSONObject(id + "_" + other);
                    if (d != null) km = d.getDouble("km");
                }
            }
            ExplanationBuilder.setZone(id, zones.getJSONObject(id).getString("name"), km);
        }
    }

    private static List<String> keys(JSONObject obj) {
        List<String> list = new ArrayList<>();
        Iterator<String> it = obj.keys();
        while (it.hasNext()) list.add(it.next());
        java.util.Collections.sort(list);   // stable order: slog_01, slog_02, ...
        return list;
    }
}
