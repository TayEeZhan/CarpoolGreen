package com.um.carpoolgreen.safety;
public class M4UnitTest {

    public static void main(String[] args) {
        int passed = 0;

        // Test 1: Valid Rating object & composite ID generation
        Rating validRating = new Rating("booking_01", "uid_passenger_01", "uid_driver_01", 5, "Punctual and safe!");
        assertTrue("Test 1a - Valid rating passes isValid()", validRating.isValid());
        assertTrue("Test 1b - Composite ID matches schema",
                "booking_01_uid_passenger_01".equals(validRating.getRatingId()));
        passed += 2;

        // Test 2: Invalid Rating cases (0 stars, 6 stars, self-rating, >300 chars)
        Rating zeroStar = new Rating("booking_01", "uid_p1", "uid_d1", 0, "Bad");
        Rating sixStar = new Rating("booking_01", "uid_p1", "uid_d1", 6, "Too high");
        Rating selfRate = new Rating("booking_01", "uid_p1", "uid_p1", 5, "Self");
        String longComment = new String(new char[301]).replace('\0', 'a');
        Rating tooLong = new Rating("booking_01", "uid_p1", "uid_d1", 4, longComment);

        assertTrue("Test 2a - 0 stars rejected", !zeroStar.isValid());
        assertTrue("Test 2b - 6 stars rejected", !sixStar.isValid());
        assertTrue("Test 2c - Self-rating rejected", !selfRate.isValid());
        assertTrue("Test 2d - Comment >300 chars rejected", !tooLong.isValid());
        passed += 4;

        // Test 3: Average rating calculation & divide-by-zero protection
        assertTrue("Test 3a - 0 ratings returns 0.0 safely",
                SafetyValidator.calculateAverageRating(0, 0) == 0.0);
        assertTrue("Test 3b - 68 stars / 14 ratings = 4.9",
                SafetyValidator.calculateAverageRating(68, 14) == 4.9);
        passed += 2;

        // Test 4: Same-gender search filter & booking eligibility (FR4.2)
        assertTrue("Test 4a - Same gender F matches F",
                SafetyValidator.matchesSearchGenderFilter(true, "F", "F"));
        assertTrue("Test 4b - Different gender M blocked when filter ON",
                !SafetyValidator.matchesSearchGenderFilter(true, "M", "F"));
        assertTrue("Test 4c - Different gender M allowed when filter OFF",
                SafetyValidator.matchesSearchGenderFilter(false, "M", "F"));
        assertTrue("Test 4d - Same-gender-only trip blocks opposite gender booking",
                !SafetyValidator.canBookTrip(true, "F", "M"));
        passed += 4;

        // Test 5: Rating eligibility by booking status & user role (FR4.1)
        assertTrue("Test 5a - Completed booking allows passenger to rate",
                SafetyValidator.canSubmitRating("completed", "uid_p1", "uid_d1", "uid_p1"));
        assertTrue("Test 5b - Confirmed (unfinished) booking blocks rating",
                !SafetyValidator.canSubmitRating("confirmed", "uid_p1", "uid_d1", "uid_p1"));
        assertTrue("Test 5c - Outsider UID cannot rate booking",
                !SafetyValidator.canSubmitRating("completed", "uid_stranger", "uid_d1", "uid_p1"));
        passed += 3;

        // Test 6: Share Trip formatted message contains key safety info (FR4.3)
        String shareMsg = SafetyValidator.buildShareTripMessage(
                "Aina Sofea", "V** 1234", "Perodua Myvi", "White",
                "PJ Section 17", "FSKTM", "2026-12-14", "08:00"
        );
        assertTrue("Test 6a - Share message includes masked plate", shareMsg.contains("V** 1234"));
        assertTrue("Test 6b - Share message includes route", shareMsg.contains("PJ Section 17 -> FSKTM"));
        passed += 2;

        System.out.println("ALL " + passed + " M4 UNIT TESTS PASSED!");
    }

    private static void assertTrue(String testName, boolean condition) {
        if (!condition) {
            throw new AssertionError("FAILED: " + testName);
        }
        System.out.println("[PASS] " + testName);
    }
}