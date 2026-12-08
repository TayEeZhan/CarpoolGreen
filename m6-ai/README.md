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

## Placeholders to replace

- `ExplanationBuilder.KG_CO2_PER_KM` (0.17): use the team's CO2 factor with a cited source.
- `ExplanationBuilder.ZONE_KM` (8 km each): use real distances from each zone to FSKTM.
