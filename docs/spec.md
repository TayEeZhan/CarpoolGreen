# CarpoolGreen: Technical Specification

**Companion to:** `prd.md` (all FR and NFR IDs below refer to it)
**Platform:** Android (Java) + Firebase
**Status:** Draft v2 (15 Dec 2026), 6 modules, aligned with the progress tracker

---

## 0. Glossary (read first)

| Term | Meaning |
|---|---|
| **Spec** | Technical specification: *how* we build what the PRD describes. |
| **Activity** | One full Android screen, e.g. the login screen. |
| **Fragment** | A reusable piece of a screen, e.g. one tab inside the home screen. |
| **RecyclerView** | The Android list widget used to show scrolling lists (trips, messages). |
| **Repository** | A Java class that hides where data comes from. Screens call the repository, and the repository talks to Firebase. |
| **Firebase** | Google's backend service, so we don't need our own server. |
| **Firebase Auth** | The Firebase login service (email and password, email verification). |
| **Cloud Firestore** | The Firebase database. It stores **documents** (like JSON objects) inside **collections** (like tables). |
| **Firebase Storage** | The Firebase file storage, for licence photos. |
| **FCM** | Firebase Cloud Messaging: push notifications to the phone. |
| **Security Rules** | Firestore and Storage rules that decide who can read or write each document. |
| **CameraX** | The Android library for using the camera. |
| **Zone** | A preset area for matching (see §6, `zones`). |
| **Seed data** | Fake but realistic data we load for testing and the demo. |

---

## 1. Scope

| In scope | Out of scope |
|---|---|
| Android app (Java), min SDK 24 (Android 7.0), to confirm | iOS |
| Firebase backend (Auth, Firestore, Storage, FCM) | Own server, in-app payment |
| Modules M1–M6 from the PRD | Live GPS tracking during rides |
| Admin screens inside the same app (admin role) | A separate web admin portal |

---

## 2. Tech stack

| Purpose | Tool | Used in |
|---|---|---|
| Language and UI | Java, XML layouts, Material Components | All |
| Login | Firebase Auth (email + password, email verification link) | M1 |
| Database | Cloud Firestore | All |
| Files | Firebase Storage (licence photos only) | M1 |
| Licence photo | Android camera intent or photo picker | M1 |
| Notifications | FCM | M1, M2, M3 |
| Charts | MPAndroidChart | M5 |
| AI suggestions | Rule-based pattern scorer (on-device or Firestore query); optional LLM API for wording only | M6 |
| Version control and tasks | GitHub (pull requests) + Trello | Team |

---

## 3. Architecture

```
┌──────────────────────── Android app (Java) ────────────────────────┐
│  Activities / Fragments  (UI, XML layouts)                         │
│          │                                                          │
│          ▼                                                          │
│  Repositories (UserRepo, TripRepo, BookingRepo, ChatRepo,           │
│                RatingRepo, CarbonRepo, VerificationRepo,            │
│                SuggestionRepo)                                      │
│          │                         │                                │
│          │                  On-device AI: suggestion scorer (M6)    │
└──────────┼──────────────────────────────────────────────────────────┘
           ▼
   Firebase: Auth · Firestore · Storage · FCM
           (Security Rules guard every read and write)
```

- **Screens never call Firebase directly.** They go through a repository, which keeps the code testable and consistent.
- Optional LLM wording (M6) is the only call to an outside AI service. If it's used, send **no personal data**, only zone names and times.

---

## 4. Screens and navigation

| # | Screen | Type | Module / FR |
|---|---|---|---|
| 1 | Splash → Login | Activity | M1 |
| 2 | Register + Verify Email (waiting screen) | Activity | FR1.1 |
| 3 | Profile Setup / Edit | Activity | FR1.3 |
| 4 | Home (bottom nav: Find Ride · My Trips · Impact · Profile) | Activity + Fragments | — |
| 5 | Become a Driver (consent → licence photo + car plate → status) | Activity | FR1.2 |
| 6 | Post / Edit Trip (drivers only, shows cost share) | Activity | FR2.1–2.3 |
| 7 | Search Trips + ranked results | Fragment | FR3.1–3.2 |
| 8 | Trip Detail + Request Seat | Activity | FR3.3 |
| 9 | Chat | Activity | FR3.3 |
| 10 | Rate Ride | Activity | FR4.1 |
| 11 | Safety (SOS, share trip) + same-gender filter | Dialog / filter | FR4.2–4.3 |
| 12 | Impact Dashboard (charts) | Fragment | FR5.1–5.2 |
| 13 | Leaderboard | Fragment | FR5.3 |
| 14 | Suggestions card (on Home) | Fragment | FR6.1–6.3 |
| 15 | Admin: Pending Drivers, Campus Stats | Activity | FR1.2, FR5.3 |

**Main flows:**
```
Register → Verify email → Profile → Home (as passenger)
Home → Profile → "Become a driver" → Consent → Licence photo + car plate → status = pending
   → Admin review → verified (role = driver, "Post Trip" unlocked) / rejected + reason
Passenger: Find Ride → results → Trip detail → Request → (driver accepts) → Chat → Ride → Rate → CO₂ added
```

**Driver gate:** "Post Trip" is hidden unless `users.role == "driver"` **and** `users.driverStatus == "verified"`. The Security Rules enforce the same check on the server, not just in the UI.

---

## 5. Design notes (for the Design and Usability marks)

- **Colours:** green primary (sustainability), dark text on light background, with contrast ratio ≥ 4.5:1.
- Touch targets ≥ 48dp, and `contentDescription` on every icon (TalkBack screen reader).
- English UI first. Add Bahasa Melayu strings only if time allows (`strings.xml`).
- Show consent text **before** the licence photo is taken.

---

## 6. Data model (Cloud Firestore)

Dates use ISO format `YYYY-MM-DD`, and timestamps use the Firestore `Timestamp`. The examples below are synthetic.

### `users/{uid}`
| Field | Type | Example |
|---|---|---|
| name | string | "Aina" |
| email | string | "aina@siswa.um.edu.my" |
| faculty | string | "FSKTM" |
| college | string | "KK12" or "off-campus" |
| homeZoneId | string | "pj_sec17" |
| gender | string | "F" |
| role | string | "passenger" \| "driver" \| "admin" |
| driverStatus | string | "none" \| "pending" \| "verified" \| "rejected" |
| ratingAvg / ratingCount | number | 4.6 / 12 |
| co2SavedKg | number | 18.4 |
| showOnLeaderboard | bool | true |
| fcmToken | string | (device token) |

### `driverVerifications/{uid}`
| Field | Type | Example |
|---|---|---|
| licenceImagePath | string | "licences/{uid}.jpg" (Storage, admin + owner only) |
| plateMasked | string | "W\*\*\*1234" |
| licenceExpiry | string | "2028-05-31" (typed by the driver, checked by the admin) |
| result | string | "pending" \| "verified" \| "rejected" |
| rejectReason | string | "Licence expired" |
| reviewedBy | string | admin uid |
| submittedAt / checkedAt | Timestamp | |

### Other collections
| Collection | Key fields |
|---|---|
| `vehicles/{id}` | ownerUid, plateMasked, model, colour, seats |
| `trips/{id}` | driverUid, originZoneId, destZoneId, date, departMin (minutes after midnight, e.g. 480 = 8:00), seatsTotal, seatsLeft, costPerPax, repeatDays [1–5], status, sameGenderOnly |
| `bookings/{id}` | tripId, passengerUid, driverUid, status (requested/confirmed/completed/cancelled), createdAt |
| `chats/{bookingId}/messages/{id}` | senderUid, text, sentAt |
| `ratings/{id}` | bookingId, fromUid, toUid, stars (1–5), comment |
| `zones/{id}` | name, type (home/campus), lat, lng, group (e.g. "PJ", "UM-South") |
| `zoneDistances/{fromId_toId}` | km, tollRM |
| `emissionFactors/car` | kgCO2PerKm *(value and source to verify)*, source, updated |
| `settings/fuel` | rmPerKm *(to verify)*, updated |
| `colleges/{id}` | name, co2SavedKg (total) |
| `searchLogs/{id}` | uid, originZoneId, destZoneId, dayOfWeek, departMin (for M6) |

---

## 7. Key logic

### 7.1 UM email check (FR1.1)
1. On register: reject unless the email ends with the allowed domain, stored in `settings/auth.allowedDomain` (default `siswa.um.edu.my`, to verify).
2. Create the account, then call `sendEmailVerification()`. Block the Home screen until `user.isEmailVerified()` is true.
3. Security Rules also check `request.auth.token.email_verified == true` and the email domain.

### 7.2 Driver verification (FR1.2)
1. Show the consent text, then take or pick a licence photo and type the car plate and licence expiry.
2. Upload the photo to Storage (`licences/{uid}.jpg`) and create `driverVerifications/{uid}` with `result = pending`.
3. The admin opens Pending Drivers, checks the photo, name, class and expiry by eye, then sets `verified` (also `role = driver`, `driverStatus = verified`) or `rejected` with a reason.
4. A rejected driver may resubmit. FCM tells the driver the result.

### 7.3 Cost share (FR2.3)
```
costPerPax = round( (km × rmPerKm + tollRM) ÷ (passengers + 1), 0.50 )
```
The driver's own share is included, so it's cost-sharing, not profit. The values for `rmPerKm` and `km` come from `settings/fuel` and `zoneDistances`.

### 7.4 Matching and ranking (FR3.1–3.2)
Query trips where:
- `originZoneId` is in the passenger's zone group
- `destZoneId` is in the destination group
- `date` is the chosen date
- `status` is "open" and `seatsLeft` > 0
- the same-gender filter is respected

Then score each trip on the phone:
```
score = 50 × (sameOriginZone ? 1 : 0.5)
      + 30 × max(0, 1 − |departMin − wantedMin| / 15)
      + 20 × (driverRatingAvg / 5)
```
Drop trips more than 15 minutes from the wanted time, then sort by score, highest first. Add a Firestore composite index on (originZoneId, destZoneId, date, status) for NFR1.

### 7.5 Booking and chat (FR3.3)
- A request creates a `bookings` document with status `requested`, and FCM notifies the driver.
- On accept, a Firestore **transaction** decrements `seatsLeft` only if it is above 0, so two passengers can't take the last seat, and sets `confirmed`.
- When the trip time passes, the driver taps "Ride completed", which sets `completed` and triggers 7.6 and the rating prompt (FR4.1).
- Chat (`chats/{bookingId}`) opens once a booking is `confirmed`.

### 7.6 CO₂ saved (FR5.1)
```
co2SavedKg = passengers × km × kgCO2PerKm
```
Each passenger would otherwise have made the trip alone in a car. Add the same amount to the driver's and each passenger's `co2SavedKg` and to their `colleges` totals, in one batch write. Show it as "≈ X kg CO₂, like charging Y phones". The comparison factor needs a cited source.

### 7.7 AI carpool suggestions (FR6.1–6.3)
1. **Learn the pattern (FR6.1):** from `searchLogs` and `bookings` over the last 4 weeks, find (origin, dest, dayOfWeek, time ±15 min) combinations that occur **≥ 2 times**.
2. **Find partners (FR6.1):** drivers whose repeating trips match ≥ 2 of those days. Rank by number of overlapping days, then by rating.
3. **Explain (FR6.2):** build the text from a template, e.g. "Aina drives PJ → FSKTM 8:00 Mon–Wed like you. Carpooling 3×/week saves about X kg CO₂ a month." An LLM may rephrase it, but numbers always come from the code.
4. **Accept (FR6.3):** one tap creates a booking request for each matching weekday of that driver's repeating trip.
5. **Evaluate:** on 20 seeded passenger profiles, check whether the top suggestion is a correct match (target ≥ 80%). Record any wrong suggestions for the report.

---

## 8. Security Rules summary (NFR2)

| Data | Who can read | Who can write |
|---|---|---|
| `users/{uid}` | The owner; others see only name, faculty and rating via a public subset | The owner, except `role`, `driverStatus` and `co2SavedKg`, which are server or admin only |
| `driverVerifications/{uid}` | The owner + admin | The owner creates (`pending`); only admin sets `verified` or `rejected` |
| `trips` | Any verified UM user | Only users with `driverStatus == "verified"` |
| `bookings`, `chats` | Only the driver and passenger in that booking | The same two users |
| `licences/{uid}.jpg` (Storage) | The owner + admin | The owner, once |
| `settings`, `emissionFactors`, `zones` | All signed-in users | Admin only |

Phone numbers are revealed only when `booking.status == "confirmed"`.

> Shortcut: `co2SavedKg` and `role` are updated from the app in a batch, checked by the rules. A Cloud Function would be safer. Upgrade to one if time allows.

---

## 9. Testing plan (for report section 5)

### 9.1 Functional test table template
| Test ID | FR | Steps | Expected | Actual | Pass/Fail |
|---|---|---|---|---|---|
| T1.1 | FR1.1 | Register with `test@gmail.com` | Rejected with a message | | |
| T1.2 | FR1.2 | Driver submits licence photo; admin rejects "expired" | Status = rejected, reason shown, "Post Trip" stays hidden | | |
| T2.3 | FR2.3 | 12 km trip, RM0.30/km, RM2 toll, 3 passengers | Cost share shown = RM1.50 | | |
| T3.2 | FR3.2 | Search PJ → FSKTM 8:00 with seed data | Trips within ±15 minutes only, ranked | | |
| T3.3 | FR3.3 | Driver accepts two requests for the last seat at the same time | Only one is confirmed | | |

Write at least one test per FR (18+).

### 9.2 NFR measurements
- **NFR1:** seed 100 trips and time 20 searches with `System.nanoTime()`. Report the average and maximum (target < 2 s).
- **NFR2:**
  - try reading another user's booking with the Rules Playground (it must be denied)
  - try opening another driver's licence photo (it must be denied)
  - check that the phone number is hidden before confirmation

### 9.3 Verification and AI tests
| Test | Data | Metric |
|---|---|---|
| UM email | 5 valid and 5 invalid domains | 100% correct |
| Suggestions (FR6.1) | 20 seeded profiles | Top-1 correct ≥ 80% |
| Explanations (FR6.2) | Same 20 profiles | Every explanation matches the real overlap (route, days, time) |

Use mock licences, or teammates' own with consent, and delete real ones after testing.

### 9.4 Usability test
5–10 UM students, each doing these tasks without help:
1. Register
2. Find a ride
3. Request a seat
4. Read the CO₂ saved

Record success, time and a 1–5 ease score, plus one quote each.

---

## 10. Repo and team conventions

- **Branches:** `main` (always runs), `feature/<module>-<short-name>`, merged through pull requests reviewed by 1 teammate.
- **Commits:** `feat: add licence photo upload`, `fix: seat count race condition`. Commit small and often, since Git history is graded evidence.
- **Java naming:** `PascalCase` classes, `camelCase` methods and variables, `UPPER_SNAKE` constants. Layout files: `activity_post_trip.xml`, `fragment_search.xml`, `item_trip.xml`.
- **Packages:** `ui.<module>`, `data.repository`, `data.model`, `ai`, `util`.
- **Secrets:** `google-services.json` is fine in a private repo. Any LLM API key goes in `local.properties`, **never committed**.
- **AI Usage Log:** add a row the same day you use an AI tool (tool, exact prompt, how you used, tested and changed the output).

---

## 11. Work split (6 members, 6 modules)

| Member | Role | Module |
|---|---|---|
| Goh Sheng Kuan | Leader / PM + developer | M1 Accounts and verification |
| Tay Ee Zhan | Software architect + developer | M2 Trip posting |
| Sun Yaxin | Lead developer | M3 Matching, booking and chat |
| Tan Pei Shing | Database developer | M4 Safety and ratings |
| SI JUNTIAN | Tester + UI developer | M5 Carbon saved and leaderboard |
| Tay Zhi Xuan | AI developer | M6 AI carpool suggestions |

Everyone codes. Everyone presents their own module in the video.

---

## 12. To verify before building

- [ ] UM student email domain
- [ ] Malaysian licence classes valid for cars (JPJ)
- [ ] Car emission factor (kg CO₂/km) and petrol cost per km, with cited sources
- [ ] Legal status of cost-sharing carpools in Malaysia
- [ ] Lecturer's view on AI-generated code
