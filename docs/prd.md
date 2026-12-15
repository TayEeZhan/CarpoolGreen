# CarpoolGreen: Product Requirements Document (PRD)

**Course:** WIA2007 Mobile Application Development, Group Project 2026/2027 Semester 1
**SDG:** 13 Climate Action, target **13.3**
**Status:** Draft v2 (15 Dec 2026), 6 modules, aligned with the progress tracker

---

## 0. Glossary (read first)

| Term | Meaning |
|---|---|
| **PRD** | Product Requirements Document. It says *what* we build and *why*. The technical *how* is in `spec.md`. |
| **SDG** | One of the UN's 17 Sustainable Development Goals. Each has numbered targets, e.g. 13.3. |
| **Target 13.3** | "Improve education, awareness-raising and human and institutional capacity on climate change mitigation, adaptation, impact reduction and early warning." |
| **Carpool** | Several people sharing one car for the same trip, instead of each driving alone. |
| **Driver / Passenger** | A driver is a verified student who owns a car and offers seats. A passenger is a student who books a seat. |
| **Cost-sharing** | Passengers pay only their share of petrol and tolls, with no profit for the driver. |
| **CO₂e** | Carbon dioxide equivalent, the standard unit for greenhouse-gas emissions, in kg. |
| **FR** | Functional requirement: something the app **must do**. |
| **NFR** | Non-functional requirement: **how well** the app must do it (speed, privacy). |
| **Admin review** | A UM admin checks a driver's licence photo and car plate by eye before approving them as a driver. |
| **Cold start** | The problem that a matching app is useless until enough drivers and passengers join. |
| **PDPA** | Malaysia's Personal Data Protection Act 2010, which governs how personal data is handled. |
| **Zone** | A preset area used for matching, e.g. "Petaling Jaya Sec 17", "Bangsar" or "FSKTM". |

---

## 1. Overview

CarpoolGreen is a UM-only carpool app. It connects **verified student drivers** with **student passengers** travelling the same route at the same time. Every shared ride shows the **CO₂ saved** compared with everyone driving alone, and adds it to the user's and their college's totals.

**Purpose statement (for the report and video):**
> CarpoolGreen raises UM students' awareness of their commuting carbon footprint and helps them cut it by making carpooling safe, cheap and easy, while giving UM anonymised data for sustainability planning.

**Why SDG 13.3:**
- Every ride teaches users their impact in CO₂ terms (*awareness*).
- Carpooling cuts emissions (*mitigation*).
- Campus-level data helps UM plan transport (*institutional capacity*).

---

## 2. Problem statement

**Who:** UM students who commute from off-campus (e.g. PJ, Bangsar, Cheras, Kerinchi) and students without cars.

**Problems:**
1. Many students drive **alone** to campus, which adds traffic, parking shortages and emissions.
2. Students without cars pay for **Grab** rides or wait for limited buses.
3. Informal carpooling happens in WhatsApp and Telegram groups, but it is **unverified, unsafe and hard to search**.
4. Students **don't know** how much CO₂ their commute produces.

**Evidence to collect** (for report section 1, Problem Context):
- [ ] Survey of 20+ students: commute mode, origin area, alone or shared, cost, willingness to carpool, safety concerns
- [ ] Photos of full parking lots or traffic at UM gates (dated)
- [ ] 3+ interviews (a driver, a non-driver, a UM security or transport staff member)
- [ ] Any UM news or report on parking or traffic (cite it)

---

## 3. Goals and success metrics

| Goal | Metric (measured in testing) |
|---|---|
| Make finding a carpool easy | A passenger finds a matching trip in **≤ 3 searches** using seeded data |
| Make carpooling trusted | **100%** of drivers are admin-verified before they can post trips |
| Raise carbon awareness | **≥ 70%** of testers can state their CO₂ saved after using the app |
| Usable by the UM community | **≥ 80%** task success in usability tests with 5–10 UM students |
| Meet the brief | 6 modules × 3 FRs, 2 NFRs, an AI feature, stakeholder evidence |

## 4. Non-goals (out of scope)

- ❌ **In-app payment.** Passengers pay drivers by cash or DuitNow outside the app.
- ❌ **Profit fares.** Cost-sharing only, to avoid acting as unlicensed e-hailing (to verify).
- ❌ Live GPS tracking during rides
- ❌ iOS version
- ❌ Non-UM users

---

## 5. Users and personas

| Persona | Description | Needs |
|---|---|---|
| **Aina, student driver** | Year-3 student driving daily from PJ to FSKTM | Share petrol cost, offer seats, ride with trusted UM students |
| **Wei Jie, student passenger** | Year-1 student in Bangsar without a car | Cheap, safe rides that fit class times |
| **Admin (Sustainability or Transport office)** | UM staff member | Review pending driver verifications, see anonymised CO₂ data |

## 6. User stories

**Passenger**
- As a passenger, I want to sign up with my UM email so only UM students use the app.
- As a passenger, I want to search trips by my area and class time so I arrive on time.
- As a passenger, I want to see that the driver is verified and rated so I feel safe.
- As a passenger, I want to see the cost share before booking so there are no surprises.

**Driver**
- As a driver, I want to submit my licence and car plate once so passengers trust me.
- As a driver, I want to post my regular trip so passengers can find me.
- As a driver, I want to accept or decline requests so I control who rides with me.

**Both**
- As a user, I want to see the CO₂ I saved so I know my impact.
- As a user, I want to rate the other person after a ride so bad users are filtered out.

**Admin**
- As an admin, I want to approve or reject pending driver verifications.
- As an admin, I want to see total CO₂ saved by college and faculty.

---

## 7. Functional requirements (6 modules × 3)

Same IDs and owners as the **Requirements** sheet in the progress tracker. Change both together.

### M1. Accounts and verification (owner: Goh Sheng Kuan)
| ID | Requirement | SDG / UM link |
|---|---|---|
| FR1.1 | The user shall register and log in with a UM student email only (`@siswa.um.edu.my`, domain to verify), confirmed through an email link. Other domains are rejected. | Keeps the community UM-only, so students trust carpooling with strangers |
| FR1.2 | A driver shall submit their **car plate and a licence photo**. The driver role is granted only after an admin approves; until then the status is "pending", or "rejected" with a reason. | Only legal, verified drivers can offer seats |
| FR1.3 | The user shall edit their profile: name, faculty, college or home zone, gender, and a privacy choice for the leaderboard. | Enables matching by area and CO₂ totals by faculty and college |

### M2. Trip posting (owner: Tay Ee Zhan)
| ID | Requirement | SDG / UM link |
|---|---|---|
| FR2.1 | A verified driver shall post a trip with origin and destination zone (home zone to FSKTM, or the return trip), date, departure time, passenger seats (1–4) and vehicle, and may set it to repeat on chosen weekdays. | Fills empty seats on trips students already make, so fewer cars on campus roads |
| FR2.2 | The driver shall edit or cancel a posted trip, and passengers with a requested or confirmed booking are notified. | Reliable trips let carpooling become a habit |
| FR2.3 | The system shall calculate and show a suggested **cost share** per passenger: (km × petrol cost per km + toll) ÷ (passengers + 1), rounded to RM0.50, so the driver also pays a share and makes no profit. | Fair, non-profit price, cheaper than driving alone or Grab |

### M3. Matching, booking and chat (owner: Sun Yaxin)
| ID | Requirement | SDG / UM link |
|---|---|---|
| FR3.1 | The passenger shall search trips by area, destination and time. | Makes finding a shared ride as easy as driving alone |
| FR3.2 | The system shall rank trips by area match and departure time within ±15 minutes. | Matches class times, so one-off rides become habits |
| FR3.3 | The passenger shall request a seat and the driver shall accept or reject it. Seats left and the booking status update, and both users can **chat** in the app without sharing phone numbers. | Driver control, and coordination without exposing personal data |

### M4. Safety and ratings (owner: Tan Pei Shing)
| ID | Requirement | SDG / UM link |
|---|---|---|
| FR4.1 | After a ride, both users shall rate each other (1–5 stars plus an optional comment), and low-rated users are flagged. | Builds a safe UM carpool community |
| FR4.2 | The passenger shall filter for **same-gender** drivers. | Addresses the safety concern students raise most |
| FR4.3 | The user shall share ride details with a friend and press an **SOS** button that calls UM security. | Lowers the risk of riding with others |

### M5. Carbon saved and leaderboard (owner: SI JUNTIAN)
| ID | Requirement | SDG / UM link |
|---|---|---|
| FR5.1 | The system shall calculate the **CO₂ saved** for every completed ride and add it to each user's total. | **Awareness, target 13.3** |
| FR5.2 | The user shall view their total CO₂ saved over time (weekly and monthly charts, plain-language comparisons). | Shows how commute choices affect emissions |
| FR5.3 | The user shall view a college and faculty **leaderboard** of CO₂ saved. The admin sees anonymised campus totals. | Friendly competition; UM planning data |

### M6. AI carpool suggestions (owner: Tay Zhi Xuan)
| ID | Requirement | SDG / UM link |
|---|---|---|
| FR6.1 | The system shall suggest **regular carpool partners** from each user's commute pattern (zone, days, time) in past searches and bookings. | Turns one-off rides into recurring carpools, a bigger CO₂ cut |
| FR6.2 | The system shall explain each suggestion, e.g. "Aina drives PJ → FSKTM at 8am Mon–Wed like you", with the estimated CO₂ saving. | Builds trust in the AI and shows users their own pattern |
| FR6.3 | The user shall accept a suggestion with one tap to set up a recurring carpool. | Lower effort, so more suggestions become real savings |

M6 is the app's only AI feature. Report it in the AI architecture section.

---

## 8. Non-functional requirements (2)

| ID | Requirement | Why it matters at UM | How we prove it |
|---|---|---|---|
| **NFR1, Performance** | Trip search results shall load in **< 2 seconds** with 100 trips in the database, on a mid-range Android phone over campus Wi-Fi. | Students search just before class; slow apps get abandoned | Time 20 searches; report the average and maximum |
| **NFR2, Privacy and security** | Personal data shall follow PDPA: phone numbers are hidden until booking; licence photos are visible only to the owner and admin. | Students share personal data and must trust the app | Security rule tests: another user cannot read a booking or licence photo; the phone number is hidden before confirmation |

---

## 9. Stakeholders and validation plan

| Stakeholder | How we engage | Output |
|---|---|---|
| Commuting students (drivers and non-drivers) | Survey (20+), 3 interviews | Requirements evidence, quotes |
| UM security or traffic office | Email or short meeting about parking and safety | Validation, SOS contact |
| UM Sustainability Centre (or equivalent office) | Email about CO₂ data use | Additional credit, adoption path |
| Residential college management | Ask about promoting the college leaderboard | Adoption path |
| 5–10 student testers | Usability test plus a short questionnaire | Testing evidence, testimonials |

---

## 10. Risks and mitigations

| Risk | Mitigation |
|---|---|
| **Cold start**: not enough users | Seed demo data; a pilot with friends who already commute together |
| **Legal**: paid rides may count as e-hailing | Cost-sharing only, no in-app payment; ask the lecturer; note it in the limitations section *(to verify)* |
| **Safety** | UM email + admin-verified licence and plate, ratings, same-gender option, SOS |
| **Fake or edited licences** | Admin checks the photo and plate by eye; state this limit honestly in the report |
| **Licence photo privacy** | Visible to the owner and admin only; explain the data use on screen and ask for consent first |
| **AI-use policy** | Log every AI prompt in the AI Usage Log; every member can explain their code |

---

## 11. Timeline (deadlines from the project brief)

| Dates | Milestone |
|---|---|
| 3–8 Dec 2026 | Survey and interviews; finalise this PRD |
| 9–22 Dec | Build M1–M6 (one owner per module) |
| 23–27 Dec | Test every FR and NFR; user testing; **code freeze 27 Dec** |
| 28 Dec – 1 Jan | Record and edit the video; **submit by 1 Jan** |
| **3 Jan 2027, 12pm** | **Video due** (10%) |
| 2–8 Jan | Write the report (≤ 15 pages, ≤ 2,500 words); **submit by 8 Jan** |
| **10 Jan 2027, 12pm** | **Report due** (10%) |
| Announced later | Peer evaluation |

---

## 12. Open questions

- [ ] Confirm with the lecturer that SDG 13.3 framing for a carpool app is acceptable.
- [ ] Confirm how much AI-generated code is allowed (see the AI Usage Log policy).
- [ ] Confirm the UM student email domain (`@siswa.um.edu.my`?).
- [ ] Is cost-sharing carpooling legal without an e-hailing licence in Malaysia?
- [ ] Does UM already run a carpool scheme or publish parking and transport data?
- [ ] Which emission factor and petrol price sources will we cite?
