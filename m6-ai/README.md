# M6 AI Recommendations (T26)

Owner: Tay Zhi Xuan. Requirements: FR6.1, FR6.2, FR6.3.

This folder holds the AI module, built and tested in a standalone practice project
while the team app skeleton (T19) is not ready yet. The files keep their package paths
(`com.example.carpoolgreenai`) and will be moved into the skeleton's `ai`, `data.model`,
`util` and `ui` packages during integration.

## What it does

1. `ai.PatternLearner` learns a passenger's regular trips: same origin, destination,
   direction and weekday, departure within +/-15 min, seen at least 2 times
   (typical time = median).
2. `ai.DriverMatcher` matches driver trips to those patterns (same route and direction,
   driver drives that day, time within 15 min, seats > 0), keeps drivers covering at
   least 2 distinct days, and ranks by matched days, then rating.
3. `ai.ExplanationBuilder` writes the "why this match" text from a template, with a
   monthly CO2 estimate. All numbers come from code; no LLM, no personal data sent out.
4. `MainActivity` + `item_suggestion.xml`: demo screen with one card per suggestion and
   an Accept button (FR6.3; confirmation only until the booking backend exists).

## Tests

Unit tests read the seed data from `../seed/` (relative to the app module), so the
`seed/` folder must sit next to the module that runs them.

- `PatternLearnerTest` (10), `DriverMatcherTest` (4), `ExplanationBuilderTest` (4), `CsvLoaderTest` (3)
- `DriverMatcherTest.allPassengersMatchAnswerKey`: 21/21 passengers match `seed/expected_matches.csv`.

## Testing with the team database mock data

`FirestoreSeedTest` runs the AI on `database/seed_data.json` (Firestore mock data from M4).
`FirestoreSeedLoader` (test helper) maps database fields to the M6 models: `uid` -> `passengerUid`,
direction derived from zone types (home -> campus = TO_CAMPUS), `driverName` -> `name`,
`seatsLeft` -> `passengerSeats`, driver rating = `ratingSum / ratingCount`, zone names and
`zoneDistances.km` -> `ExplanationBuilder.setZone(...)`.
Needs `testImplementation("org.json:json:20240303")` in `app/build.gradle.kts`.

Expected: the 3 mock searchLogs (Mon/Tue/Wed, once each) give no suggestion, because a pattern needs
at least 2 occurrences on the same day. With one more week of searches, Aina Sofea (trip_01) is
suggested for Mon-Wed, about 10.7 kg CO2 a month.

## Data notes

- `ExplanationBuilder.KG_CO2_PER_KM` = 0.171 (UK DEFRA 2024 average petrol car, from the team database).
- Old CSV seed zones still use a placeholder 8 km each; database zones use real `zoneDistances`.
- Days 1-7 = Mon-Sun. An invalid day or time is shown as "Error" instead of crashing.
