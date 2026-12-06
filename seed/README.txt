T26 seed data v5 (synthetic test data for the AI module: T26 build, T31 evaluation)

From the team: home zones Pacific Star, Ryan & Miho, SouthLink & SouthView, On-campus dormitory, KL Gateway Residence;
campus = FSKTM; one driver per car, 0-4 passengers (passengerSeats max 4); school days Mon-Thu, classes 8am-6pm;
approx travel time to FSKTM: Ryan & Miho 12 min, Pacific Star 12-13, SouthLink & SouthView 8-11, KL Gateway 8,
on-campus 5-10 (bus or car). Times are approximate because of traffic.

NEW in v5: return trips (FSKTM -> home). direction = TO_CAMPUS or FROM_CAMPUS (it can be worked out from originZoneId).
A return trip is just a trip whose origin is fsktm and whose destination is a home zone, so the matching logic is the same.
NOTE: spec FR3.1 only lets drivers post "origin zone -> UM destination". Return trips need the trip-posting module
(M2) and the database to allow a UM origin. Confirm with the team before relying on this.

Made up by AI (edit/verify): names, ratings, days, class and return times, who matches whom.
departMin = minutes after midnight, hour*60 + minute (460 = 7:40, 1020 = 17:00). Number form so the matcher can test
"+/-15 minutes" by subtraction. dayOfWeek / repeatDays: 1 = Mon ... 4 = Thu. km distances not included yet.

passenger_history.csv: 4 weeks (9 Nov - 4 Dec 2026) of fake searches/bookings, both directions.
expected_matches.csv: DRAFT answer key. Re-check by hand against spec 7.7 before using it for T31.

Rules: pattern = same (origin, dest, day, time within +/-15 min) seen >= 2 times. A driver matches if their trips cover
>= 2 DISTINCT days of the passenger's patterns (a round trip on one day counts as 1 day). Rank by matched days, then rating.
P13-P16 are "no suggestion" cases. P03 tests the distinct-day rule. P21 is a return-only passenger.

Formatted with AI help (see AI Usage Log).
