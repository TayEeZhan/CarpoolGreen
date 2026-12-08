# M2 Trip Posting: how it works (for the video and Q&A)

Owner: Tay Ee Zhan · FR2.1, FR2.2, FR2.3 · Branch `feature/m2-trip-posting`

## 1. What M2 does, in one breath

A verified driver posts a trip: where from, where to, which day, what time, how many seats. The app suggests a fair price per passenger. The driver can edit or cancel it later, and booked passengers get told.

## 2. Why it matters for SDG 13.3

Every seat a driver posts is a seat that would otherwise drive to campus empty. More filled seats means fewer cars at UM, and fewer emissions. The fair price makes carpooling cheaper than driving alone or Grab, so more students switch.

## 3. The files (part 1, done)

| File | What it does | Say this in the video |
|---|---|---|
| `data/model/Trip.java` | One trip as it is stored in Firestore. Empty constructor + getters/setters, because Firestore needs them to turn a document into a Java object. | "Trip is our data model. Firestore maps each document straight into this class." |
| `data/model/TripFields.java` | All Firestore field names as constants, e.g. `ORIGIN_ZONE_ID = "originZoneId"`. | "If the database team renames a field, we change it in one place only." |
| `util/CostShareCalculator.java` | The fair price formula. | See section 4. |
| `util/TripValidator.java` | Checks a trip before it is saved. Returns a list of error messages to show on screen. | See section 5. |
| `util/TimeUtil.java` | Turns 7:40 into 460 and back. | See section 6. |

## 4. Cost share (FR2.3), the key question you will get

**Formula:** `(km × RM per km + toll) ÷ (passenger seats + 1)`, rounded to the nearest RM0.50.

- **Why "+1"?** The driver is also in the car, so the driver pays one share too. That makes it cost-sharing, not profit, which keeps us away from unlicensed e-hailing.
- **Why round to RM0.50?** Passengers pay in cash or DuitNow; RM4.37 is awkward, RM4.50 is easy.
- **Worked example:** 12 km × RM0.25 + RM1.60 toll = RM4.60. Three seats + driver = 4 shares. 4.60 ÷ 4 = 1.15, rounded to the nearest 0.50 = **RM1.00**.
- **How rounding works in code:** `Math.round(x * 2) / 2.0`. Doubling turns halves into whole numbers, round, then halve again.
- **Bad input:** negative km, price or toll, or seats outside 1 to 4, throws an error instead of showing a wrong price.
- **Where km and RM/km come from:** `zoneDistances` and `settings/fuel` in Firestore, so we can update the petrol price without a new app release. The exact values still need a cited source.

## 5. Validation (FR2.1)

The validator gives one clear message per problem, so the form can show all of them at once:

1. Origin and destination must both be set and different.
2. **Exactly one end must be on campus.** Home → FSKTM is a normal trip; FSKTM → home is a return trip. Home → home or campus → campus is not allowed (not a UM commute).
3. Date must be a real date in `YYYY-MM-DD` (so 30 Feb is rejected) and not in the past.
4. Time must be 00:00–23:59, and if the trip is today it must be later than now.
5. Seats 1 to 4 (one driver per car, 4 passengers max, from our seed data).
6. Repeat days 1 (Mon) to 7 (Sun), no duplicates. Empty means a one-off trip.

**Why dates are strings, not `LocalDate`:** our minimum Android version is 7.0 (SDK 24). `java.time` needs SDK 26 or extra setup. `YYYY-MM-DD` strings also sort correctly, so "is this before today?" is a simple string compare.

## 6. Time as minutes (departMin)

7:40 is stored as `7 × 60 + 40 = 460`. Numbers make "within ±15 minutes" (M3 matching) a simple subtraction: `|460 − 470| = 10`, so it matches.

## 7. Testing

56 JUnit tests cover every formula case, every rule and every error. All pass. Run them in Android Studio: right-click `app/src/test` → Run tests. Screenshot the green result for the Test Log.

## 8. Still to build (part 2, after the skeleton from T19)

- `TripRepository`: save, edit and cancel a trip in Firestore (screens never call Firebase directly).
- Post Trip screen (`activity_post_trip.xml`), My Trips list (`item_trip.xml`), Edit / Cancel.
- Cancel sets `status = "cancelled"` (we keep the record) and notifies booked passengers through FCM.

## 9. Likely lecturer questions

- *Why not let the driver set any price?* Profit would make it e-hailing; the formula keeps it fair and legal.
- *What if petrol price changes?* It is read from Firestore `settings/fuel`, not hard-coded.
- *How do you stop invalid trips?* `TripValidator` checks before saving, and Firestore Security Rules check again on the server (only verified drivers can write trips).
- *How did you use AI?* OpenCode (DeepSeek) drafted the code from our written spec; Claude reviewed it, fixed two issues (one seat-limit constant, a time range check), and the unit tests verify it. Every prompt is in the AI Usage Log.
