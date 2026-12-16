package com.um.carpoolgreen.safety;

/**
 * - FR4.1: Rating eligibility & average star calculation
 * - FR4.2: Same-gender ride filter & booking eligibility check
 * - FR4.3: Formatting safe trip-sharing text
 * - FR4.4: UM Security emergency contact constant
 */
public class SafetyValidator {

    // FR4.4: Universiti Malaya 24/7 Security Office hotline
    public static final String UM_SECURITY_PHONE = "0379673582";

    // FR4.2: Check if a trip should be displayed when passenger toggles "Same Gender Only"
    public static boolean matchesSearchGenderFilter(boolean filterSameGenderOnly,
                                                    String driverGender,
                                                    String passengerGender) {
        if (!filterSameGenderOnly) {
            return true;
        }
        if (driverGender == null || passengerGender == null) {
            return false;
        }
        return driverGender.trim().equalsIgnoreCase(passengerGender.trim());
    }

    // FR4.2: Check if a passenger is allowed to book a specific trip (matches firestore.rules)
    public static boolean canBookTrip(boolean tripSameGenderOnly,
                                      String driverGender,
                                      String passengerGender) {
        if (!tripSameGenderOnly) {
            return true;
        }
        if (driverGender == null || passengerGender == null) {
            return false;
        }
        return driverGender.trim().equalsIgnoreCase(passengerGender.trim());
    }

    // FR4.1: Check whether a user is allowed to submit a rating for a booking
    public static boolean canSubmitRating(String bookingStatus,
                                          String currentUid,
                                          String driverUid,
                                          String passengerUid) {
        if (bookingStatus == null || !"completed".equalsIgnoreCase(bookingStatus.trim())) {
            return false;
        }
        if (currentUid == null || currentUid.trim().isEmpty()) {
            return false;
        }
        // Only the driver or passenger of this exact booking can rate
        return currentUid.equals(driverUid) || currentUid.equals(passengerUid);
    }

    // FR4.1: Calculate average star rating from users/{uid} ratingSum & ratingCount
    public static double calculateAverageRating(long ratingSum, long ratingCount) {
        if (ratingCount <= 0) {
            return 0.0;
        }
        double rawAverage = (double) ratingSum / ratingCount;
        // Round to 1 decimal place (e.g., 4.8)
        return Math.round(rawAverage * 10.0) / 10.0;
    }

    // FR4.3: Format clean plain-text trip summary for WhatsApp / SMS sharing
    public static String buildShareTripMessage(String driverName,
                                               String plateMasked,
                                               String carModel,
                                               String carColour,
                                               String originZone,
                                               String destZone,
                                               String date,
                                               String departTimeFormatted) {
        String safeDriver = (driverName != null && !driverName.isEmpty()) ? driverName : "Verified UM Driver";
        String safePlate = (plateMasked != null && !plateMasked.isEmpty()) ? plateMasked : "N/A";
        String safeCar = ((carColour != null ? carColour + " " : "") + (carModel != null ? carModel : "Car")).trim();

        return "CarpoolGreen Safety Trip Share:\n"
                + "Driver: " + safeDriver + "\n"
                + "Vehicle: " + safeCar + " (" + safePlate + ")\n"
                + "Route: " + originZone + " -> " + destZone + "\n"
                + "Date & Time: " + date + " at " + departTimeFormatted + "\n"
                + "Shared via UM CarpoolGreen.";
    }
}