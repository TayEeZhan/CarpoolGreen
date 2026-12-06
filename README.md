# CarpoolGreen 🚗🌱

A carpool app for UM students only. Verified student drivers post trips. Passengers search and book seats. Every shared ride shows the CO₂ it saved.

**Course:** WIA2007 Mobile Application Development, Group Project 2026/2027 Semester 1
**SDG:** 13 Climate Action, target **13.3** (awareness and capacity on climate change mitigation)
**Platform:** Android (Java, XML layouts) + Firebase (Auth, Firestore, Storage, FCM)

Payment is cost-sharing only and happens outside the app.

---

## Team and modules

| Module | Owner | Branch |
|---|---|---|
| M1 Accounts & Verification (UM email login, driver verification, profile) | Goh Sheng Kuan (Leader / PM) | `feature/m1-accounts` |
| M2 Trip Posting (post, edit, cancel, fair cost share) | Tay Ee Zhan (Software Architect) | `feature/m2-trip-posting` |
| M3 Matching & Booking (search, rank ±15 min, request, accept, chat) | Sun Yaxin (Lead Developer) | `feature/m3-matching-booking` |
| M4 Safety & Ratings (ratings, same-gender filter, share ride, SOS) | Tan Pei Shing (Database Developer) | `feature/m4-safety-ratings` |
| M5 Carbon Saved & Leaderboard | Si Juntian (Tester + UI) | `feature/m5-carbon-leaderboard` |
| M6 AI Recommendations (regular carpool partners) | Tay Zhi Xuan (AI Developer) | `feature/m6-ai-suggestions` |

---

## Getting started

1. Install **Android Studio** (latest stable) with JDK 17.
2. Clone the repo:
   ```
   git clone https://github.com/TayEeZhan/CarpoolGreen.git
   ```
3. Get `google-services.json` from the team Drive and put it in `app/`.
4. If you use an LLM API key, put it in `local.properties`. **Never commit it.**
5. Open the project in Android Studio and run it on an emulator or phone (min SDK 24).

The Android project skeleton comes from T19 (Sun Yaxin). Until it is on `main`, start your screens and logic on your own branch.

---

## How we work with Git

- `main` must always build and run. **Nobody pushes to `main` directly.**
- Work on your module branch, or on a short branch from it, for example `feature/m2-cost-share`.
- Before you start each day: `git pull origin main` into your branch.
- Open a **pull request** into `main`. **1 teammate must review and approve it** before it is merged.
- Commit small and often. Git history is graded evidence.
- Commit messages:
  - `feat: add trip posting form`
  - `fix: seat count race condition`
  - `docs: update README`
  - `test: add cost share unit tests`

### Code conventions

- Classes `PascalCase`, methods and variables `camelCase`, constants `UPPER_SNAKE`.
- Layouts: `activity_post_trip.xml`, `fragment_search.xml`, `item_trip.xml`.
- Packages: `ui.<module>`, `data.repository`, `data.model`, `ai`, `util`.
- Screens never call Firebase directly. They call a repository class in `data.repository`.

### Secrets

- `google-services.json` is OK in this **private** repo.
- API keys go in `local.properties`, which `.gitignore` already excludes.

---

## Evidence and logs (these earn marks)

- **Tracker:** update your tasks every Friday by 6pm. Don't mark your own task Done.
- **Drive file names:** `TaskID_YourName_what-it-is`, e.g. `T22_TayEeZhan_trip-posting-screenshot.png`. Add `-v2` for a new version.
- **Time Log:** 20+ hours each.
- **AI Usage Log (required):** this project is **UM AI policy Level 2**. Add a row the same day you use an AI tool, with:
  1. the tool
  2. the exact prompt
  3. how you used, tested and changed the output

  You must be able to explain every line of your own module.
