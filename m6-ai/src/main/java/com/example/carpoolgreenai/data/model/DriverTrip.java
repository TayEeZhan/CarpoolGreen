package com.example.carpoolgreenai.data.model;

import androidx.annotation.NonNull;

import java.util.List;

public class DriverTrip {
    private final String tripId;
    private final String driverUid;
    private final String name;
    private final String direction;
    private final String originZoneId;
    private final String destZoneId;
    private final int departMin;
    private final List<Integer> repeatDays;
    private final int passengerSeats;
    private final double ratingAvg;

    public DriverTrip (String tripId, String driverUid, String name, String direction, String originZoneId, String destZoneId, int departMin, List<Integer> repeatDays, int passengerSeats, double ratingAvg) {
        this.tripId = tripId;
        this.driverUid = driverUid;
        this.name = name;
        this.direction = direction;
        this.originZoneId = originZoneId;
        this.destZoneId = destZoneId;
        this.departMin = departMin;
        this.repeatDays = repeatDays;
        this.passengerSeats = passengerSeats;
        this.ratingAvg = ratingAvg;
    }

    public String getTripId() {
        return tripId;
    }

    public String getDriverUid() {
        return driverUid;
    }

    public String getName() {
        return name;
    }

    public String getDirection() {
        return direction;
    }

    public String getOriginZoneId() {
        return originZoneId;
    }

    public String getDestZoneId() { return destZoneId; }

    public int getDepartMin() {
        return departMin;
    }

    public List<Integer> getRepeatDays() {
        return repeatDays;
    }

    public int getPassengerSeats() {
        return passengerSeats;
    }

    public double getRatingAvg() {
        return ratingAvg;
    }

    @NonNull
    @Override
    public String toString() {
        return tripId + " " + name + " " + originZoneId + "->" + destZoneId + " days" + repeatDays + " at " + departMin;
    }
}
