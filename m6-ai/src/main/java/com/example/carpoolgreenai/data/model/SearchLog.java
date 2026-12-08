package com.example.carpoolgreenai.data.model;

public class SearchLog {
    private final String passengerUid;
    private final String name;
    private final String source;
    private final String direction;
    private final String originZoneId;
    private final String destZoneId;
    private final String date;
    private final int dayOfWeek;
    private final int departMin;

    public SearchLog(String passengerUid, String name, String source, String direction, String originZoneId, String destZoneId, String date, int dayOfWeek, int departMin) {
        this.passengerUid = passengerUid;
        this.name = name;
        this.source = source;
        this.direction = direction;
        this.originZoneId = originZoneId;
        this.destZoneId = destZoneId;
        this.date = date;
        this.dayOfWeek = dayOfWeek;
        this.departMin = departMin;
    }

    public String getPassengerUid() {
        return passengerUid;
    }

    public String getName() {
        return name;
    }

    public String getSource() {
        return source;
    }

    public String getDirection() {
        return direction;
    }

    public String getOriginZoneId() {
        return originZoneId;
    }

    public String getDestZoneId() {
        return destZoneId;
    }

    public String getDate() {
        return date;
    }

    public int getDayOfWeek() {
        return dayOfWeek;
    }

    public int getDepartMin() {
        return departMin;
    }

    @Override
    public String toString() {
        return passengerUid + " " + originZoneId + "->" + destZoneId + " day " + dayOfWeek + " at " + departMin;
    }
}