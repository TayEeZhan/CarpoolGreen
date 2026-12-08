package com.example.carpoolgreenai.data.model;

import com.example.carpoolgreenai.data.model.DriverTrip;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** One suggested carpool partner (a driver) for one passenger. */
public class Suggestion {
    private final String passengerUid;
    private final String driverUid;
    private final String driverName;
    private final double driverRating;
    private final Set<Integer> matchedDays = new TreeSet<>();     // 1 = Mon ... 4 = Thu, sorted, no duplicates
    private final List<DriverTrip> matchedTrips = new ArrayList<>();
    private int ridesPerWeek = 0; // one per matched pattern (trip + day
    private String explanation = "";

    public Suggestion(String passengerUid, String driverUid, String driverName, double driverRating) {
        this.passengerUid = passengerUid;
        this.driverUid = driverUid;
        this.driverName = driverName;
        this.driverRating = driverRating;
    }

    /** Record that this driver's trip matches one of the passenger's patterns on this day. */
    public void addMatch(DriverTrip trip, int dayOfWeek) {
        matchedDays.add(dayOfWeek);
        ridesPerWeek ++;
        if (!matchedTrips.contains(trip)) matchedTrips.add(trip);
    }

    public String getPassengerUid() { return passengerUid; }
    public String getDriverUid() { return driverUid; }
    public String getDriverName() { return driverName; }
    public double getDriverRating() { return driverRating; }
    public Set<Integer> getMatchedDays() { return matchedDays; }
    public List<DriverTrip> getMatchedTrips() { return matchedTrips; }
    public int getRidesPerWeek() { return ridesPerWeek; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    @Override
    public String toString() {
        return passengerUid + " -> " + driverUid + " " + driverName + " days" + matchedDays + " rating " + driverRating;
    }
}