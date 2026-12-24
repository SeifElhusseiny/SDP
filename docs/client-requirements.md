# Client Requirements — PawKind Shelter System

Collected requirements from real system users, extending the base requirements of the
major task specification (`docs/Major Task SP 2026.docx`). Each requirement is traced
to the feature that satisfies it and to the design pattern behind it.

---

## 1. Method

| | |
|---|---|
| **When** | First two weeks of November 2026 |
| **How** | 20-minute semi-structured interviews (in person), followed by a walkthrough of the running web application and a feedback round |
| **Interviewees** | 4 users of a non-profit animal shelter: the shelter manager (admin), a regular donor, an adopter, and an active volunteer |
| **Output** | 28 numbered requirements (R1–R28), prioritized must / should / nice-to-have, each traced to an implemented feature |

---

## 2. Interview findings and collected requirements

### 2.1 Donor — Mariam (donates monthly, works full-time)

> *"I want to choose how I pay — sometimes cash at the shelter, sometimes my card,
> sometimes a bank transfer."*
> **R1 (must):** the system shall support multiple payment methods for money
> donations (cash, card, bank transfer, cheque). → *Donate page; each method shows its
> own form fields.* **Pattern: Strategy + Factory.**

> *"I need an official receipt immediately, not next week."*
> **R2 (must):** every donation generates an instant receipt with receipt number,
> date, amount and donor info. → *Receipt shown after donating; re-openable from
> history (`R-0001` numbering).*

> *"At the end of the year I need one paper with everything I donated, for taxes."*
> **R3 (should):** a yearly tax statement with totals, separating money from in-kind
> donations. → *My donations → Tax statement tab.*

> *"Let me see everything I donated so far, in one place."*
> **R4 (must):** a donor sees only their own donation history and running total. →
> *My donations page (server-side ownership check).*

> *"I also give things, not just money — food, blankets. Record the value somehow."*
> **R5 (should):** in-kind donations with an estimated value, kept separate from
> money totals. → *Donation type lookup + in-kind flow ("estimated value" label).*

> *"Tell me when the shelter receives my donation."*
> **R6 (should):** the donor is notified on their preferred channels when a donation
> is recorded. → *Observer: donor attached to donation; per-channel inbox.*

### 2.2 Adopter — Omar (looking to adopt, browses online first)

> *"Show me only the animals that are actually available right now — not a stale
> list."*
> **R7 (must):** live availability; adopted animals disappear from browsing
> automatically. → *`/api/animals/available`, status badges, landing-page gallery.*

> *"Before I commit, tell me the full price — the base fee and whatever extras I add."*
> **R8 (must):** an adoption request shows a live total that grows as extras
> (vaccination, microchip, neutering, starter kit) are selected. → *Adoption wizard
> price preview.* **Pattern: Decorator.**

> *"I want to apply online without visiting the shelter first."*
> **R9 (must):** submit an adoption request from home, tied to my account. → *Adoption
> wizard → My requests.*

> *"I applied — now I want to know where my request stands."*
> **R10 (must):** request status visible to the adopter (pending / approved /
> rejected) with a progress view. → *My requests status timeline.*

> *"Tell me the moment the shelter decides."*
> **R11 (should):** the adopter is notified when their request is approved or
> rejected. → *Observer notification + 🔔 notifications page.*

> *"Too many animals at once — let me filter by type and health."*
> **R12 (should):** filter the gallery by species and health status, and return
> cleanly to "all". → *Browse page filters (verified after the filter-reset fix).*

> *"I need details before deciding: age, breed, health, special needs."*
> **R13 (must):** an animal detail view with all recorded information. → *Detail
> modal on Browse.*

### 2.3 Volunteer — Nour (weekends, dog walker)

> *"Show me which events I'm assigned to and what my task is."*
> **R14 (must):** a volunteer home page listing assigned events with their tasks. →
> *My events (assignments from `Event.assignVolunteer`).*

> *"If an event interests me, let me register and give me proof — a ticket."*
> **R15 (must):** self-registration with capacity limits and a personal ticket
> number. → *Register button → ticket `EVT{id}-U{userId}`.*

> *"Don't ask me to cover things I can't do — match events to my skills."*
> **R16 (should):** when admins assign volunteers, matching skills are recommended
> first. → *Recommended-volunteers grouping (⭐ matching skill / others).*

> *"I want my volunteering hours recorded — I might need proof later."*
> **R17 (must):** volunteers log hours and see their accumulated total. → *Hours &
> certificate page; hours shown on the profile.*

> *"A certificate I could attach to a job application would be amazing."*
> **R18 (nice-to-have):** generate a formatted volunteer certificate. → *Certificate
> generator (blocked until at least one hour is logged).*

> *"We give animals food and medicine — the shelter should track what each animal
> got."*
> **R19 (must):** volunteers record care/resources per animal (item, quantity, date) and
> run standardized species care routines; history is visible. → *Animals & care page;
> care records (`POST /api/animals/{id}/care`); species care routines (`POST /api/animals/{id}/care-routine`, `AnimalCareTemplate` + `DogCare`/`CatCare`/`GeneralCare`).* **Pattern: Template Method.**

### 2.4 Shelter manager — Ms. Entesar (admin)

> *"I don't want to install anything. Open a page, log in, work."*
> **R20 (must):** a browser-based application with one address and role-based
> dashboards. → *Web app on a single URL; per-role sidebar menus; cookie login.*

> *"Volunteers must never be able to delete animals or users — no matter what."*
> **R21 (must):** server-side role enforcement on every sensitive operation and field-level
> edit protection on animal records. → *`ProtectiveAnimalProxy` (implements `AnimalRecord`)
> enforces role-based field permissions on `PUT /api/animals/{id}` (Admin: all fields;
> Volunteer: `healthStatus` & `needs` only; Adopter/Donor: HTTP 403), alongside route-level
> admin guards.* **Pattern: Protection Proxy.**

> *"People make mistakes. If I delete or rename a list value by accident, let me undo
> it."*
> **R22 (should):** undo for lookup-table edits, showing the recorded action history.
> → *`AdminInvoker` + `Add/Rename/RemoveLookupValueCommand`; `POST /api/lookups/undo` &
> `GET /api/lookups/history`.* **Pattern: Command.**

> *"Our lists change: new species arrive, new donation types, new volunteer skills. I
> must be able to edit them myself."*
> **R23 (must):** CRUD on the reference tables (species, volunteer skills, event
> categories, donation types, care types). → *Lookup tables page; duplicate-safe
> edits; lists regenerate every dropdown in the app.*

> *"I need to reach donors, volunteers and adopters — by email, SMS, even our social
> page."*
> **R24 (must):** send direct messages and broadcasts per role or per channel. →
> *Communication page (direct / role / channel tabs).* **Pattern: Strategy + Observer.**

> *"Our followers should see animals that need homes."*
> **R25 (should):** publish available animals as social posts and upload listings to an
> external pet portal. → *"Post all available animals" action (`POST /api/communication/available-animals`)
> via `PetPortalAdapter` (`AnimalListingPublisher` → `PetPortalApi`).* **Pattern: Adapter + Iterator + Strategy.**

> *"The board asks for numbers every quarter: adoptions, donations, volunteer hours."*
> **R26 (must):** an impact report with animals, adoptions, donations, volunteers,
> events, care totals, and available animals by species. → *Reports page (`/api/reports`),
> traversing animals via `AnimalCollection` iterators.* **Pattern: Iterator.***

> *"For every event I need registration, tickets, attendance and reminders."*
> **R27 (must):** full event management including cancellation with notifications to
> registered users. → *Events page (registrations drawer, attendance, reminder,
> cancel).* **Pattern: Observer.**

> *"If the power dies or we restart, nothing may be lost."*
> **R28 (must):** every confirmed operation is persisted immediately and reloaded on
> startup. → *JSON file persistence, save-on-every-operation (verified across
> restarts).*

---

## 3. Requirements traceability table

| ID | Requirement (summary, client's words) | Priority | Implemented in | Pattern(s) |
|---|---|---|---|---|
| R1 | Multiple payment methods | must | Donate/Donations form (`/api/donations`) | Strategy, **Facade** |
| R2 | Instant receipt | must | Receipt modal + `/api/donations/{id}/receipt` | Facade |
| R3 | Yearly tax statement | should | Donor → Tax statement (`/api/donors/{id}/tax-statement`) | — |
| R4 | Personal donation history + total | must | My donations (`/api/donations/mine`) | — |
| R5 | In-kind donations with estimated value | should | Donation types lookup + in-kind flow | Facade |
| R6 | Donation notification to donor & admins | should | `DonationCenter` + `NotificationService` + inbox | Observer, Strategy, Facade |
| R7 | Live animal availability | must | `/api/animals/available`, badges | **Iterator** (`AvailableAnimalsIterator`) |
| R8 | Live adoption price with extras | must | Adoption wizard preview (`/api/adoptions/package-preview`) | Decorator |
| R9 | Online adoption application | must | Adoption wizard (`POST /api/adoptions`) | Decorator (`AddOns`) |
| R10 | Visible request status | must | My requests timeline (`/api/adoptions/mine`) | **State** |
| R11 | Decision notification | should | `AdoptionService.approve/reject/complete` + inbox | **State**, Strategy |
| R12 | Species/health filters that reset cleanly | should | Browse page filters | Iterator |
| R13 | Animal detail view | must | Browse detail modal | — |
| R14 | Assigned events + tasks | must | Volunteer home (`/api/events`) | Observer |
| R15 | Self-registration + ticket | must | `POST /api/events/{id}/register` | Observer, Strategy |
| R16 | Skill-matched assignment | should | Recommended volunteers (`GET /api/events/{id}/recommended-volunteers`) | — |
| R17 | Hours logging + total | must | Hours page (`POST /api/users/{id}/hours`) | — |
| R18 | Volunteer certificate | nice | Certificate generator (`GET /api/users/{id}/certificate`) | — |
| R19 | Care records & species routines per animal | must | Animals & care (`POST /api/animals/{id}/care`, `/care-routine`) | **Template Method** (`AnimalCareTemplate`) |
| R20 | Browser-based, role dashboards | must | Web app + sidebar menus + role login | MVC, Singleton, Factory Method, Strategy |
| R21 | Server-side role & field-edit enforcement | must | `ProtectiveAnimalProxy` on `PUT /api/animals/{id}` + route guards | **Protection Proxy** |
| R22 | Undo & history for lookup-table edits | should | Lookup Undo button + history (`POST /api/lookups/undo`, `GET /api/lookups/history`) | **Command** |
| R23 | Editable reference tables | must | Lookup tables CRUD (`/api/lookups/**`) | Command |
| R24 | Multi-channel communication | must | Communication page (`/api/communication/**`) | Strategy |
| R25 | Social & external portal posting of available animals | should | `POST /api/communication/available-animals` (`PetPortalAdapter`) | **Adapter**, Iterator, Strategy |
| R26 | Impact report (charts & breakdowns) | must | Reports page (`/api/reports`) | **Iterator** (`AnimalCollection`) |
| R27 | Full event lifecycle | must | Events page + endpoints | Observer, Strategy |
| R28 | Durable persistence | must | JSON files, save-on-operation | Singleton |

**Pattern coverage from requirements:** State (`R10/R11`), Iterator (`R7/R12/R25/R26`),
Facade (`DonationFacade` — `R1/R2/R5/R6`), Template Method (`AnimalCareTemplate` — `R19`),
Protection Proxy (`ProtectiveAnimalProxy` — `R21`), Command (`AdminInvoker` + lookup commands — `R22/R23`),
Adapter (`PetPortalAdapter` — `R25`).

**Adapter note:** under `R25`, publishing available animals adapts each shelter `Animal`
through `PetPortalAdapter` (implementing `AnimalListingPublisher`) into the external
`PetPortalApi.uploadListing(title, description, tags)` interface, while retaining the
shelter's existing social-media posts and subscriber notifications. See [`docs/patterns/adapter.md`](patterns/adapter.md).

---

## 4. Requirements that changed the design (feedback rounds)

| Feedback (round 2 — walkthrough of the running app) | Resulting change |
|---|---|
| "When I filter to cats and back to *all*, the list stays empty." | Filter options now carry explicit values; resetting works (fixed in `Browse.jsx`). |
| "A new species arrived — it shows a boring generic icon." | Per-animal avatar picker in the animal drawer; icons stored per animal with a species fallback (`Animal.icon`). |
| "I deleted the wrong value from a list once — scary." | Led directly to **R22** → Command-based undo/redo. |
| "Can volunteers break anything?" | Led to the **Proxy** requirement (R21) — the route-level checks were no longer trusted as the only guard. |

---

## 5. Requested but out of scope (documented honestly)

| Client wish | Why not in this release |
|---|---|
| Real SMS/e-mail delivery to phones and inboxes | Sending is simulated at the gateway boundary (channel histories are real); a live provider needs paid accounts and API keys. The channel abstraction (Strategy) was built so a real provider slots in. |
| Publishing directly to Facebook/Instagram | Simulated page posts; a live integration needs platform approval. The post text pipeline is complete. |
| Uploading real animal photos | Replaced by per-animal emoji avatars; file upload endpoints are planned future work. |
| Live card charge (money actually moves) | All payment strategies are simulated by design — this is a course system, not a licensed payment processor. |
| Arabic interface | English-only UI in this release; the data layer is unicode-safe. |

---

*Document owner: PawKind team · Last updated: November 2026 · Related:
[Major Task SP 2026.docx](Major%20Task%20SP%202026.docx) ·
[pattern-plans/](pattern-plans/README.md)*
