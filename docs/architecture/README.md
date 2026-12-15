# T18: Architecture and AI data flow

![CarpoolGreen architecture](T18_TayEeZhan_architecture-diagram.png)

- Source: `architecture.svg` (edit this, then re-export the PNG).
- Layers: screens (Activities/Fragments) -> repositories -> Firebase. Screens never call Firebase directly.
- AI (M6) runs on the phone from `searchLogs` + `bookings`. Rules follow `seed/README.txt` on `feature/m6-ai-suggestions`.
- Collection names follow the T17 database design (`database/DATABASE_SCHEMA.md`). App-wide settings are constants in the app, not Firestore documents.
