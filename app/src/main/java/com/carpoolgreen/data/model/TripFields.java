package com.carpoolgreen.data.model;

/**
 * Firestore collection and field names for {@link Trip}.
 */
public final class TripFields {

    /** Firestore collection that stores trips. */
    public static final String COLLECTION = "trips";

    /** Field name for the unique trip ID. */
    public static final String TRIP_ID = "tripId";

    /** Field name for the driver's UID. */
    public static final String DRIVER_UID = "driverUid";

    /** Field name for the vehicle ID. */
    public static final String VEHICLE_ID = "vehicleId";

    /** Field name for the origin zone ID. */
    public static final String ORIGIN_ZONE_ID = "originZoneId";

    /** Field name for the destination zone ID. */
    public static final String DEST_ZONE_ID = "destZoneId";

    /** Field name for the trip date. */
    public static final String DATE = "date";

    /** Field name for the departure time in minutes after midnight. */
    public static final String DEPART_MIN = "departMin";

    /** Field name for the total number of seats. */
    public static final String SEATS_TOTAL = "seatsTotal";

    /** Field name for the number of seats still available. */
    public static final String SEATS_LEFT = "seatsLeft";

    /** Field name for the cost share per passenger. */
    public static final String COST_PER_PAX = "costPerPax";

    /** Field name for the repeat days. */
    public static final String REPEAT_DAYS = "repeatDays";

    /** Field name for the trip status. */
    public static final String STATUS = "status";

    /** Field name for the same-gender-only flag. */
    public static final String SAME_GENDER_ONLY = "sameGenderOnly";

    private TripFields() {
        // Utility class: prevent instantiation.
    }
}
