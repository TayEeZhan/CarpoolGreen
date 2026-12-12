# CarpoolGreen — Cloud Firestore Database Schema (Final v1)
**SDG:** 13.3 Climate Action | **Platform:** Android (Java) + Firebase Cloud Firestore
**Owner:** Tan Pei Shing (Database Developer)

---

## 1. Key Simplifications & Architectural Decisions
1. **Merged `users` & `publicProfiles`:** All user fields live in `users/{uid}` to avoid duplicate writes across two collections. Phone numbers are **never** exposed in public search results; they are only written into `bookings/{id}` after a booking reaches `confirmed` status (satisfies FR5.1 & NFR2).
2. **Client-Side Firestore Transactions (No Cloud Functions):** Rating sums (`ratingSum`, `ratingCount`) and CO₂ totals (`co2SavedKg`) are updated atomically from the Android app using `FirebaseFirestore.runTransaction(...)`, avoiding paid Blaze plan requirements.
3. **Time as `departMin`:** Departure time is stored as minutes after midnight (e.g., `08:00` = `480`) so the ±15-minute matching window uses fast integer range math (`Math.abs(departMin - wantedMin) <= 15`).
4. **Immutable Snapshots & Composite Rating Keys:**
   - `ratings/{bookingId}_{fromUid}` uses a composite document ID so a user cannot rate the same ride twice.
   - `carbonLogs` snapshots `kmShared` and `kgCO2PerKm` at ride completion so future fuel/emission updates do not alter historical records.
5. **Static App Constants:** App-wide constants (e.g., UM Security SOS hotline, `@siswa.um.edu.my` domain check) are stored in `Constants.java` rather than extra Firestore `settings` documents.

---

## 2. Collections & Data Dictionary

### 2.1 `users/{uid}` (Owned by M1; read by signed-in UM users, updated by M1/M4/M5)
| Field | Type | Example | Notes |
|---|---|---|---|
| `name` | `string` | `"Aina Sofea"` | Display name |
| `email` | `string` | `"u2104512@siswa.um.edu.my"` | Must end with `@siswa.um.edu.my` |
| `phone` | `string` | `"012-3456789"` | Private; copied to `bookings` only after `confirmed` |
| `faculty` | `string` | `"FSKTM"` | Faculty code |
| `collegeId` | `string` | `"KK12"` | Residential college ID or `"off-campus"` |
| `homeZoneId` | `string` | `"pj_sec17"` | Foreign key → `zones/{id}` |
| `gender` | `string` | `"F"` | `"M"` or `"F"` (for same-gender filter) |
| `role` | `string` | `"passenger"` | `"passenger"` \| `"driver"` \| `"admin"` |
| `driverStatus` | `string` | `"none"` | `"none"` \| `"pending"` \| `"verified"` \| `"rejected"` |
| `ratingSum` | `number` | `68` | Total stars received (display avg = `ratingSum / ratingCount`) |
| `ratingCount` | `number` | `14` | Total ratings received |
| `co2SavedKg` | `number` | `24.5` | Cumulative CO₂ saved (kg) |
| `showOnLeaderboard` | `boolean` | `true` | Privacy toggle (FR1.3) |
| `fcmToken` | `string` | `"eX9..."` | Push notification token |
| `createdAt` | `Timestamp` | Server timestamp | Account creation time |

### 2.2 `driverVerifications/{uid}` (Owned by M1; no face images or embeddings stored — NFR2)
| Field | Type | Example | Notes |
|---|---|---|---|
| `licenceNumberMasked` | `string` | `"*****1234"` | Masked licence number only |
| `licenceClass` | `string` | `"D"` | Valid car class (`"D"` or `"DA"`) |
| `licenceExpiry` | `string` | `"2028-05-31"` | ISO date (`YYYY-MM-DD`) |
| `licenceNameMatchesProfile` | `boolean` | `true` | OCR name match result |
| `licenceImagePath` | `string` | `"licences/{uid}.jpg"` | Firebase Storage path (owner + admin only) |
| `livenessPassed` | `boolean` | `true` | Blink + head-turn check passed |
| `faceMatchScore` | `number` | `0.78` | Cosine similarity (0.0 – 1.0) |
| `result` | `string` | `"verified"` | `"verified"` \| `"pending"` \| `"rejected"` |
| `rejectReason` | `string` | `""` | Populated if rejected |
| `reviewedBy` | `string` | `"auto"` | `"auto"` or admin `uid` |
| `checkedAt` | `Timestamp` | Server timestamp | Verification timestamp |

### 2.3 `vehicles/{vehicleId}` (Owned by M1/M2)
| Field | Type | Example | Notes |
|---|---|---|---|
| `ownerUid` | `string` | `"uid_driver_01"` | Foreign key → `users/{uid}` |
| `plateMasked` | `string` | `"V** 1234"` | Masked car plate |
| `model` | `string` | `"Perodua Myvi"` | Car model |
| `colour` | `string` | `"White"` | Car colour |
| `seats` | `number` | `3` | Available passenger seats |

### 2.4 `trips/{tripId}` (Written by M2; `seatsLeft` updated by M3 transaction)
| Field | Type | Example | Notes |
|---|---|---|---|
| `driverUid` | `string` | `"uid_driver_01"` | Must have `driverStatus == "verified"` |
| `driverName` | `string` | `"Aina Sofea"` | Denormalized snapshot for fast list rendering |
| `driverGender` | `string` | `"F"` | Denormalized snapshot for same-gender filtering |
| `vehicleId` | `string` | `"veh_01"` | Foreign key → `vehicles/{id}` |
| `originZoneId` | `string` | `"pj_sec17"` | Foreign key → `zones/{id}` |
| `destZoneId` | `string` | `"fsktm"` | Foreign key → `zones/{id}` |
| `date` | `string` | `"2026-12-14"` | ISO date (`YYYY-MM-DD`) |
| `departMin` | `number` | `480` | Minutes after midnight (`480` = 08:00) |
| `seatsTotal` | `number` | `3` | Total seats offered |
| `seatsLeft` | `number` | `2` | Decremented atomically in booking transaction |
| `costPerPax` | `number` | `1.50` | RM cost-share per passenger (rounded to RM0.50) |
| `repeatDays` | `array<number>` | `[1, 2, 3]` | `1` = Mon ... `7` = Sun |
| `status` | `string` | `"open"` | `"open"` \| `"full"` \| `"cancelled"` \| `"completed"` |
| `sameGenderOnly` | `boolean` | `false` | Restricts booking to same gender as `driverGender` |
| `createdAt` | `Timestamp` | Server timestamp | Creation time |

### 2.5 `bookings/{bookingId}` (Written by M3; read/updated only by driver & passenger)
| Field | Type | Example | Notes |
|---|---|---|---|
| `tripId` | `string` | `"trip_01"` | Foreign key → `trips/{id}` |
| `driverUid` | `string` | `"uid_driver_01"` | Foreign key → `users/{uid}` |
| `passengerUid` | `string` | `"uid_passenger_01"` | Foreign key → `users/{uid}` |
| `status` | `string` | `"confirmed"` | `"requested"` \| `"confirmed"` \| `"completed"` \| `"cancelled"` |
| `driverPhone` | `string` | `"012-3456789"` | Written only after `status == "confirmed"` |
| `passengerPhone` | `string` | `"011-22334455"` | Written only after `status == "confirmed"` |
| `createdAt` | `Timestamp` | Server timestamp | Request time |
| `updatedAt` | `Timestamp` | Server timestamp | Last status update |

### 2.6 `chats/{bookingId}/messages/{messageId}` (Subcollection under `bookings` — Owned by M3)
| Field | Type | Example | Notes |
|---|---|---|---|
| `senderUid` | `string` | `"uid_passenger_01"` | Must match `driverUid` or `passengerUid` of parent booking |
| `text` | `string` | `"I am waiting at Block A gate."` | Max 500 characters |
| `sentAt` | `Timestamp` | Server timestamp | Message timestamp |

### 2.7 `ratings/{bookingId}_{fromUid}` (Owned by M4)
| Field | Type | Example | Notes |
|---|---|---|---|
| `bookingId` | `string` | `"booking_01"` | Must reference a `completed` booking |
| `fromUid` | `string` | `"uid_passenger_01"` | Rater UID |
| `toUid` | `string` | `"uid_driver_01"` | Recipient UID |
| `stars` | `number` | `5` | Integer `1` to `5` |
| `comment` | `string` | `"Punctual and safe!"` | Optional, max 300 characters |
| `createdAt` | `Timestamp` | Server timestamp | Immutable once created |

### 2.8 `carbonLogs/{logId}` (Owned by M5)
*Note: Each completed booking writes 1 log for the passenger and 1 log for the driver. Campus/College totals sum **passenger logs only** so a shared ride is never double-counted.*
| Field | Type | Example | Notes |
|---|---|---|---|
| `bookingId` | `string` | `"booking_01"` | Foreign key → `bookings/{id}` |
| `tripId` | `string` | `"trip_01"` | Foreign key → `trips/{id}` |
| `uid` | `string` | `"uid_passenger_01"` | Recipient UID |
| `role` | `string` | `"passenger"` | `"driver"` \| `"passenger"` |
| `collegeId` | `string` | `"KK12"` | Snapshot of user's college |
| `facultyId` | `string` | `"FSKTM"` | Snapshot of user's faculty |
| `kmShared` | `number` | `5.2` | Snapshot from `zoneDistances` |
| `kgCO2PerKm` | `number` | `0.171` | Snapshot from `emissionFactors/car` |
| `co2SavedKg` | `number` | `0.89` | `kmShared * kgCO2PerKm` |
| `createdAt` | `Timestamp` | Server timestamp | Completion timestamp |

### 2.9 `searchLogs/{logId}` (Written by M3, read by M6 AI Recommendations)
| Field | Type | Example | Notes |
|---|---|---|---|
| `uid` | `string` | `"uid_passenger_01"` | Searching user UID |
| `originZoneId` | `string` | `"pj_sec17"` | Searched origin zone |
| `destZoneId` | `string` | `"fsktm"` | Searched destination zone |
| `dayOfWeek` | `number` | `1` | `1` = Mon ... `7` = Sun |
| `departMin` | `number` | `480` | Wanted departure time |
| `createdAt` | `Timestamp` | Server timestamp | Used for 4-week rolling pattern window |

### 2.10 Reference Collections (Seeded once; read by all signed-in UM users)
- **`zones/{zoneId}`**: `name` (string), `type` (`"home"` \| `"campus"`), `lat` (number), `lng` (number), `group` (string, e.g., `"PJ"`, `"UM-North"`)
- **`zoneDistances/{fromId_toId}`**: `km` (number), `tollRM` (number)
- **`colleges/{collegeId}`**: `name` (string), `co2SavedKg` (number)
- **`emissionFactors/car`**: `kgCO2PerKm` (number), `source` (string), `updated` (string)