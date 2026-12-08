package com.carpoolgreen.data.model;

import java.util.List;

/**
 * Firestore POJO representing a carpool trip posted by a verified driver.
 */
public class Trip {

    /** Status for a trip that still has seats available. */
    public static final String STATUS_OPEN = "open";

    /** Status for a trip whose seats are all taken. */
    public static final String STATUS_FULL = "full";

    /** Status for a trip cancelled by its driver. */
    public static final String STATUS_CANCELLED = "cancelled";

    /** Status for a trip that has already been completed. */
    public static final String STATUS_COMPLETED = "completed";

    private String tripId;
    private String driverUid;
    private String vehicleId;
    private String originZoneId;
    private String destZoneId;
    private String date;
    private int departMin;
    private int seatsTotal;
    private int seatsLeft;
    private double costPerPax;
    private List<Integer> repeatDays;
    private String status;
    private boolean sameGenderOnly;

    /**
     * Required empty constructor for Firestore deserialization.
     */
    public Trip() {
    }

    /**
     * Returns the unique trip ID.
     */
    public String getTripId() {
        return tripId;
    }

    /**
     * Sets the unique trip ID.
     */
    public void setTripId(String tripId) {
        this.tripId = tripId;
    }

    /**
     * Returns the UID of the driver who posted the trip.
     */
    public String getDriverUid() {
        return driverUid;
    }

    /**
     * Sets the UID of the driver who posted the trip.
     */
    public void setDriverUid(String driverUid) {
        this.driverUid = driverUid;
    }

    /**
     * Returns the ID of the vehicle used for the trip.
     */
    public String getVehicleId() {
        return vehicleId;
    }

    /**
     * Sets the ID of the vehicle used for the trip.
     */
    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    /**
     * Returns the zone ID where the trip starts.
     */
    public String getOriginZoneId() {
        return originZoneId;
    }

    /**
     * Sets the zone ID where the trip starts.
     */
    public void setOriginZoneId(String originZoneId) {
        this.originZoneId = originZoneId;
    }

    /**
     * Returns the zone ID where the trip ends.
     */
    public String getDestZoneId() {
        return destZoneId;
    }

    /**
     * Sets the zone ID where the trip ends.
     */
    public void setDestZoneId(String destZoneId) {
        this.destZoneId = destZoneId;
    }

    /**
     * Returns the trip date in YYYY-MM-DD format.
     */
    public String getDate() {
        return date;
    }

    /**
     * Sets the trip date in YYYY-MM-DD format.
     */
    public void setDate(String date) {
        this.date = date;
    }

    /**
     * Returns the departure time as minutes after midnight.
     */
    public int getDepartMin() {
        return departMin;
    }

    /**
     * Sets the departure time as minutes after midnight.
     */
    public void setDepartMin(int departMin) {
        this.departMin = departMin;
    }

    /**
     * Returns the total number of seats offered.
     */
    public int getSeatsTotal() {
        return seatsTotal;
    }

    /**
     * Sets the total number of seats offered.
     */
    public void setSeatsTotal(int seatsTotal) {
        this.seatsTotal = seatsTotal;
    }

    /**
     * Returns the number of seats still available.
     */
    public int getSeatsLeft() {
        return seatsLeft;
    }

    /**
     * Sets the number of seats still available.
     */
    public void setSeatsLeft(int seatsLeft) {
        this.seatsLeft = seatsLeft;
    }

    /**
     * Returns the cost share per passenger in RM.
     */
    public double getCostPerPax() {
        return costPerPax;
    }

    /**
     * Sets the cost share per passenger in RM.
     */
    public void setCostPerPax(double costPerPax) {
        this.costPerPax = costPerPax;
    }

    /**
     * Returns the repeat days (1 = Monday to 7 = Sunday), or an empty list for a one-off trip.
     */
    public List<Integer> getRepeatDays() {
        return repeatDays;
    }

    /**
     * Sets the repeat days (1 = Monday to 7 = Sunday), or an empty list for a one-off trip.
     */
    public void setRepeatDays(List<Integer> repeatDays) {
        this.repeatDays = repeatDays;
    }

    /**
     * Returns the trip status.
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the trip status.
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Returns whether the trip is limited to passengers of the same gender.
     */
    public boolean isSameGenderOnly() {
        return sameGenderOnly;
    }

    /**
     * Sets whether the trip is limited to passengers of the same gender.
     */
    public void setSameGenderOnly(boolean sameGenderOnly) {
        this.sameGenderOnly = sameGenderOnly;
    }
}
