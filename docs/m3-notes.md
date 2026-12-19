M3 notes



B2–B4 · Skeleton (Day 2)
Package: com.carpoolgreen.
Ee Zhan already uses data.model and util, the same names as the B4 table.



E1 · Test accounts and test data (Day 4)
The rules require email_verified, so console test accounts are denied. Waiting for Pei Shing (Q1).

Console writes ignore the rules, so test trips added by hand are fine.

users fields: name, gender "M"/"F", homeZoneId, role, driverStatus "verified", ratingSum, ratingCount, phone.

trips fields: driverUid, driverName, driverGender, originZoneId, destZoneId, date "YYYY-MM-DD", departMin, seatsTotal, 
seatsLeft, costPerPax, repeatDays, status, sameGenderOnly, createdAt.

Zone IDs and groups aren't agreed yet. Waiting for Pei Shing and Zhi Xuan (Pei Shing Q7). T-F needs two home zones in the same group.



E2 · TripRanker (Day 4)

Rating average = ratingSum / ratingCount. Use 3.0 when ratingCount is 0.

Time is departMin (int). The window is Math.abs(departMin - wantedMin) <= 15.



E3–E5 · Search screen, search repository, results (Day 5)

Use the TripFields constants, not typed strings.

Fill the "To" dropdown from zones with type = "campus" (there are fsktm and kk12).

Query: destZoneId, date, status == "open". Then filter seatsLeft > 0 on the phone.

A repeating trip is currently one document. Waiting for Ee Zhan (Q1).

driverName is in the trip, so load users only for ratings.

Reuse TimeUtil for "08:10" text and CostShareCalculator for "RM x per person".

searchLogs fields: uid (must be your own UID), originZoneId, destZoneId, dayOfWeek, departMin, createdAt = serverTimestamp().

dayOfWeek is 1 = Mon … 7 = Sun. Convert from Calendar with DayUtil.toTeamDay() and use a UTC calendar.



E6 · Request seat (Day 6)

Booking ID: tripId + "_" + myUid.

Create needs: passengerUid = me, status = "requested", driverUid matching the trip, trip open.

Same-gender trips need driverGender on the trip. Waiting for Ee Zhan (Q4).

tx.get on a new booking is denied. Waiting for Pei Shing (Q4).

A request after a cancel is denied. Waiting for Pei Shing (Q3).



E7 · Accept / reject / cancel (Day 6)

Accept transaction: change only status, driverPhone and updatedAt on the booking. Also change seatsLeft (and status = "full" if 0) on the trip. Ask Ee Zhan (Q2) who sets "full".

The passenger's app writes passengerPhone when its listener sees confirmed.

Reject: there is no rejected yet, so it has to use cancelled. Waiting for Pei Shing (Q2).

Passenger cancel: the booking goes to cancelled, and if it was confirmed, seatsLeft + 1. The rules allow this.

Set updatedAt on every update.

Phones show only when the booking is confirmed (NFR2).



E8 · Ride completed (Day 7)

The driver may change confirmed to completed.



E9 · Chat (Day 7)

Path chats/{bookingId}/messages, fields senderUid (= me), text (≤ 500), sentAt.

Read and send work only when the booking is confirmed or completed.



F5 · Rules (Day 6 and Day 8)
<<<<<<< HEAD

=======
>>>>>>> 6bf7e378c2ada2c91f523d7a1b43720d451da71c
Security problems to fix with Pei Shing: the phone is readable by everyone (Q5), and any user can change any trip's seatsLeft (Q6).
