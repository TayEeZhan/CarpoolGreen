You are writing plain Java 8 code (no Android or Firebase imports) for an Android carpool app. Minimum Android SDK 24, so do NOT use java.time. Create these files exactly, nothing else:

1. app/src/main/java/com/carpoolgreen/data/model/Trip.java
   Firestore POJO: public no-arg constructor, private fields with public getters and setters.
   Fields: String tripId, String driverUid, String vehicleId, String originZoneId, String destZoneId,
   String date (format YYYY-MM-DD), int departMin (minutes after midnight, 460 = 07:40), int seatsTotal, int seatsLeft,
   double costPerPax, List<Integer> repeatDays (1 = Mon ... 7 = Sun, empty = one-off trip),
   String status, boolean sameGenderOnly.
   Status constants: STATUS_OPEN = "open", STATUS_FULL = "full", STATUS_CANCELLED = "cancelled", STATUS_COMPLETED = "completed".

2. app/src/main/java/com/carpoolgreen/data/model/TripFields.java
   final class with public static final String constants for every Firestore field name of Trip
   (e.g. ORIGIN_ZONE_ID = "originZoneId") and COLLECTION = "trips". Private constructor.

3. app/src/main/java/com/carpoolgreen/util/CostShareCalculator.java
   final class, private constructor.
   public static double suggestCostPerPax(double km, double rmPerKm, double tollRm, int passengerSeats)
   formula: (km * rmPerKm + tollRm) / (passengerSeats + 1), then rounded to the NEAREST 0.50 (Math.round(x * 2) / 2.0).
   The +1 is the driver's own share, so the driver makes no profit. passengerSeats = seats the driver offers.
   Throw IllegalArgumentException if km < 0, rmPerKm < 0, tollRm < 0, or passengerSeats is not 1..4 (MAX_PASSENGER_SEATS = 4).

4. app/src/main/java/com/carpoolgreen/util/TimeUtil.java
   final class, private constructor.
   static int toDepartMin(int hour, int minute)  (throw IllegalArgumentException outside 0..23 / 0..59)
   static String formatDepartMin(int departMin)  -> "07:40" (24h, zero padded)

5. app/src/main/java/com/carpoolgreen/util/TripValidator.java
   final class, private constructor.
   public static List<String> validate(Trip trip, Set<String> campusZoneIds, String todayIso, int nowMin)
   Returns a list of error messages (empty list = valid). Rules, one message each:
   - origin and destination must be set and different
   - exactly one of origin / destination must be in campusZoneIds (to campus, or a return trip from campus)
   - date must match YYYY-MM-DD and must not be before todayIso (ISO strings compare correctly as strings)
   - departMin must be 0..1439; if date equals todayIso, departMin must be after nowMin
   - seatsTotal must be 1..4
   - repeatDays values must be 1..7 with no duplicates (null or empty is allowed)

6. JUnit 4 tests in app/src/test/java/com/carpoolgreen/util/:
   CostShareCalculatorTest, TimeUtilTest, TripValidatorTest. Cover normal cases, rounding (e.g. 12 km * 0.25 + 1.60 toll over 3 seats = 1.15 -> 1.00; 10 km * 0.30 + 0 over 1 seat = 1.50),
   every validation rule, and every IllegalArgumentException.

Style: PascalCase classes, camelCase methods, UPPER_SNAKE constants, short Javadoc on public methods. Do not create build files.
