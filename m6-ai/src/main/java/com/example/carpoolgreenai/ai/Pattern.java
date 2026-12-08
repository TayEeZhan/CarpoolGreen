package com.example.carpoolgreenai.ai;

/** One regular trip a passenger makes: same route, same weekday, similar time. */
public class Pattern {
    private final String passengerUid;
    private final String direction;      // TO_CAMPUS or FROM_CAMPUS
    private final String originZoneId;
    private final String destZoneId;
    private final int dayOfWeek;         // 1 = Mon ... 4 = Thu
    private final int typicalDepartMin;  // median departMin of the group
    private final int count;             // how many logs support this pattern

    public Pattern(String passengerUid, String direction, String originZoneId, String destZoneId,
                   int dayOfWeek, int typicalDepartMin, int count) {
        this.passengerUid = passengerUid;
        this.direction = direction;
        this.originZoneId = originZoneId;
        this.destZoneId = destZoneId;
        this.dayOfWeek = dayOfWeek;
        this.typicalDepartMin = typicalDepartMin;
        this.count = count;
    }

    public String getPassengerUid() { return passengerUid; }
    public String getDirection() { return direction; }
    public String getOriginZoneId() { return originZoneId; }
    public String getDestZoneId() { return destZoneId; }
    public int getDayOfWeek() { return dayOfWeek; }
    public int getTypicalDepartMin() { return typicalDepartMin; }
    public int getCount() { return count; }

    @Override
    public String toString() {
        return passengerUid + " " + direction + " " + originZoneId + "->" + destZoneId
                + " day=" + dayOfWeek + " time=" + (typicalDepartMin / 60) + ":"
                + String.format("%02d", typicalDepartMin % 60) + " seen=" + count;
    }
}