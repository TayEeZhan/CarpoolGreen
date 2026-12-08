package com.carpoolgreen.util;

/**
 * Calculates a fair per-passenger cost share so the driver makes no profit.
 */
public final class CostShareCalculator {

    /** Maximum number of passenger seats a trip may offer. */
    public static final int MAX_PASSENGER_SEATS = 4;

    private CostShareCalculator() {
        // Utility class: prevent instantiation.
    }

    /**
     * Suggests the cost per passenger from distance, running cost, tolls and offered seats.
     *
     * <p>The driver's own share is included by dividing by {@code passengerSeats + 1}.</p>
     *
     * @param km             trip distance in kilometres
     * @param rmPerKm        running cost in RM per kilometre
     * @param tollRm         total toll cost in RM
     * @param passengerSeats number of seats offered to passengers (1 to 4)
     * @return the cost per passenger rounded to the nearest RM 0.50
     * @throws IllegalArgumentException if a cost input is negative or the seat count is out of range
     */
    public static double suggestCostPerPax(double km, double rmPerKm, double tollRm, int passengerSeats) {
        if (km < 0) {
            throw new IllegalArgumentException("km must not be negative");
        }
        if (rmPerKm < 0) {
            throw new IllegalArgumentException("rmPerKm must not be negative");
        }
        if (tollRm < 0) {
            throw new IllegalArgumentException("tollRm must not be negative");
        }
        if (passengerSeats < 1 || passengerSeats > MAX_PASSENGER_SEATS) {
            throw new IllegalArgumentException(
                    "passengerSeats must be between 1 and " + MAX_PASSENGER_SEATS);
        }

        double totalCost = km * rmPerKm + tollRm;
        double perPassenger = totalCost / (passengerSeats + 1);
        return Math.round(perPassenger * 2) / 2.0;
    }
}
