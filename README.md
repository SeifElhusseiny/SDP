<div align="center">

# 🐾 PawKind Shelter System

**A Java + React animal-shelter management web application — built around classic design patterns**

Adoptions · Donations · Events · Volunteers · Communication · Impact reports

![Java](https://img.shields.io/badge/Java-17+-e76f00?style=for-the-badge&logo=openjdk&logoColor=white)
![React](https://img.shields.io/badge/React-19-61dafb?style=for-the-badge&logo=react&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-4-06b6d4?style=for-the-badge&logo=tailwindcss&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-7-646cff?style=for-the-badge&logo=vite&logoColor=white)
![Backend](https://img.shields.io/badge/dependencies-zero-F97316?style=for-the-badge&logo=coffee&logoColor=white)

[Quick start](#-getting-started) · [Screenshots](#-screenshots) · [Design patterns](#-design-patterns) · [API reference](#-rest-api-reference) · [Run guide](docs/RUN_STEPS.md)

<img src="docs/screenshots/admin-dashboard.png" alt="PawKind admin dashboard" width="820"/>

*A live look at the shelter: stat cards, the pending-adoption queue, upcoming events and donation charts.*

</div>

---

> 🖥️ The original Java Swing desktop version is preserved forever on the
> [`swing-version`](https://github.com/SeifElhusseiny/SDP/tree/swing-version) branch.

## ✨ Highlights

- **Zero-dependency backend** — plain Java on the JDK's built-in HTTP server; compiles with a single `javac`, no Maven, no downloaded jars
- **Modern SPA frontend** — React 19 + Tailwind CSS 4 "warm shelter" theme, served by the same Java server in production
- **13 design patterns, working for real** — Singleton, Factory Method + DI, Strategy, Decorator, Observer, MVC, State, Command, Adapter, Iterator, Façade, Template Method and Proxy (see the [pattern guide](#-design-patterns) with live demos of each)
- **Four role dashboards** — Admin, Adopter, Donor, Volunteer, each with server-side authorization
- **Human-readable persistence** — the whole database is six JSON files in `data/`
- **~50 documented REST endpoints** — every form in the UI is generated from the backend's factory lists

## 🖼️ Screenshots

| | |
|---|---|
| **Public landing page** with live available-pet gallery | **Admin dashboard** with charts and quick actions |
| ![Landing page](docs/screenshots/landing.png) | ![Animals gallery](docs/screenshots/admin-animals.png) |
| **Adopter — browse pets** with filters | **Adoption wizard** with live Decorator price preview |
| ![Browse pets](docs/screenshots/adopter-browse.png) | ![Adoption wizard](docs/screenshots/adopter-wizard.png) |
| **My requests** with status timeline and toast feedback | |
| ![My requests](docs/screenshots/adopter-requests.png) | |

## 📋 Table of Contents

1. [Technologies](#-technologies)
2. [Architecture](#-architecture)
3. [Design Patterns](#-design-patterns)
4. [User Roles & Screens](#-user-roles--screens)
5. [Features](#-features)
6. [REST API Reference](#-rest-api-reference)
7. [Getting Started](#-getting-started)
8. [Demo Accounts](#-demo-accounts)
9. [Data Files](#-data-files)
10. [Security](#-security)
11. [Project Structure](#-project-structure)
12. [Team Workflow & Git](#-team-workflow--git)
13. [Documentation](#-documentation)

## 🧰 Technologies

| Layer | Technology | Why |
|---|---|---|
| Backend | Java 17+ (JDK built-in `HttpServer`) | Zero dependencies, plain `javac`, fully transparent code |
| API style | REST + JSON, cookie sessions | Simple for `fetch()`, stateless frontend |
| Frontend | React 19 + Vite 7 | Component model, instant dev server |
| Styling | Tailwind CSS 4 | Utility classes + custom warm-shelter theme |
| Routing (SPA) | React Router 7 | Role-guarded client-side routes |
| Charts | Recharts | Dashboard and report visualisations |
| Persistence | Hand-rolled JSON reader/writer (`shelter/database/Json.java`) | No JSON library; data files stay human-readable |

## 🏛️ Architecture

The system keeps a strict separation: the **model, patterns and services never import
anything from the web layer**, so the same core could serve any kind of UI.

```text
┌────────────────────────────────────────────────────────────┐
│  VIEW — React SPA (frontend/)                              │
│  landing · login · signup · role dashboards · components   │
└──────────────────────┬─────────────────────────────────────┘
                       │ fetch() JSON + SID cookie
┌──────────────────────▼─────────────────────────────────────┐
│  CONTROLLER — shelter/web/                                 │
│  WebServer (HttpServer) · Router · Ctx · Sessions          │
│  10 route classes: auth, animals, users, donations,        │
│  events, adoptions, lookups, reports, communication, opts  │
└──────────────────────┬─────────────────────────────────────┘
                       │ method calls (params in, objects out)
┌──────────────────────▼─────────────────────────────────────┐
│  SERVICE — shelter/service/                                │
│  Animal · User · Donation · Event · Adoption ·             │
│  Lookup · Report · Communication services                  │
│  ALL business rules live here (validation, guards, notify) │
└──────────────────────┬─────────────────────────────────────┘
                       │
┌──────────────────────▼─────────────────────────────────────┐
│  MODEL — shelter/model + shelter/database + shelter/patterns│
│  ShelterModel (Singleton) · entities · Validator ·         │
│  JsonDatabase (JSON files) · all design-pattern classes    │
└────────────────────────────────────────────────────────────┘
```

Every mutating service call saves to JSON immediately — there is no "save button";
refreshing or restarting never loses a confirmed operation.

**One request, end to end** — submitting an adoption request with add-ons:

```text
1. React wizard calls  POST /api/adoptions  {"animalId":5, "addOns":["Vaccination"]}
2. Router.java matches the route and fills the {id} path params
3. Ctx.java reads the JSON body and checks the session cookie → logged-in Adopter
4. AdoptionService.create():
     - validates the animal is Available
     - DECORATOR: wraps BasicAdoption with each selected add-on factory
     - ShelterModel.addAdoption() + JsonDatabase.save()   (persisted immediately)
5. The enriched request (package description + cost) returns as JSON (HTTP 201)
6. The frontend shows a success toast and refreshes "My requests"
```

## 🎨 Design Patterns

The heart of the project. Each pattern lists **where it lives** and **how to
demonstrate it in the running app** — handy for a viva or grading session.

### 1 · Singleton — `shelter/model/ShelterModel.java`, `shelter/database/JsonDatabase.java`

- Private constructor + `getInstance()`; the whole JVM shares one data store and one
  file-persistence object.
- `ShelterModel` holds five `LinkedHashMap`s (users, animals, donations, events,
  adoptions) plus the five lookup tables and ID generators.
- **Demo:** data written through the API survives a server restart — the same
  `JsonDatabase` singleton wrote and reloads the files.

### 2 · Factory Method + Dependency Injection — `shelter/patterns/factory/`

Four factory families, all built once in `ShelterFacade` and **injected** (constructor
parameters) into services, routes and the JSON loader:

| Family | Abstract factory | Concrete factories | Used for |
|---|---|---|---|
| Users | `AbstractUserFactory` | Admin / Adopter / Donor / Volunteer factories | Signup, admin add-user, loading users from JSON |
| Payments | `AbstractPaymentFactory` | Cash / Card / Bank transfer / Cheque factories | Donation form and payment execution |
| Notifications | `AbstractNotificationFactory` | Email / SMS / Social-media factories | Channel lists, sending, notification histories |
| Adoption add-ons | `AbstractPackageAddonFactory` | Vaccination / Microchip / Neutering / Starter-kit factories | The adoption wizard and package rebuilding |

- **Demo:** `GET /api/options` returns the channel / payment / add-on lists **from the
  factory objects themselves** — the React forms are literally generated from the
  factories.
- Public signup is restricted to the Adopter/Donor factories (`AuthenticationService`).

### 3 · Strategy — `shelter/patterns/strategy/`

- **Payments:** interface `PaymentStrategy` (`getRequiredDetails`, `isValidDetail`,
  `pay`, `getReference`) with four interchangeable implementations. The donation form
  asks the chosen strategy which fields it needs (`GET /api/payment-details`) and
  validates each field through it — Cash needs nothing, Card demands a 16-digit
  number, and the stored reference is masked (`Card ****1111`).
- **Notifications:** interface `NotificationStrategy` (`send`) with Email / SMS /
  Social-media implementations; `NotificationService` is the context that swaps
  strategies at runtime.
- **Demo:** pick *Card* vs *Cash* in the donate form — the form fields and validation
  change per strategy.

### 4 · Decorator — `shelter/patterns/decorator/`

- Component: `AdoptionPackage` (`getCost`, `getDescription`) · Concrete component:
  `BasicAdoption` (base fee **500 EGP**) · Decorator: `PackageDecorator` · Concrete
  decorators: Vaccination, Microchip, Neutering, Starter kit.
- `AdoptionService` wraps `BasicAdoption` with each selected add-on; `JsonDatabase`
  rebuilds the same chain from the saved add-on names on every load.
- **Demo:** tick add-ons in the adoption wizard — description and total update live
  via `POST /api/adoptions/package-preview` (e.g. Basic + Vaccination = **800 EGP**).

### 5 · Observer — `shelter/patterns/observer/`

- `Subject` (`attach`, `detach`, `notifyObservers`) is implemented by `Event` and
  `Donation`; `Observer` (`update`) is implemented by every `User`.
- A new donation notifies the donor and all Admins; event changes, cancellations and
  reminders notify every registered user. Each `User.update()` re-dispatches the
  message through the **Strategy** for each preferred channel and archives it in
  per-channel history lists.
- **Demo:** approve an adoption request as Admin → log in as the adopter → the
  approval appears in their 🔔 Notifications page (SMS / Social, whatever they prefer).

### 6 · MVC

| Part | Where |
|---|---|
| **Model** | `shelter/model/` (entities, `Validator`), `shelter/service/` (business operations), `shelter/database/` (persistence) |
| **View** | `frontend/` — the React SPA (plus the JSON responses themselves) |
| **Controller** | `shelter/web/` — routes translate HTTP requests into service calls |

### 7 · State — `shelter/patterns/state/`

- `AdoptionState` interface (`approve`, `reject`, `getName`) with `PendingState`,
  `ApprovedState` and `RejectedState`. `AdoptionRequest` holds a state object and
  delegates `approve()` / `reject()` to it — there is no `if (status.equals(...))`.
- Only `PendingState` can move on; the final states refuse with a clear message.
  `AdoptionStates.fromName()` rebuilds the right state when the JSON is loaded.
- **Demo:** approve a request, then try to reject it → *"This request is already
  Approved and cannot be rejected."* (HTTP 409).

### 8 · Command — `shelter/patterns/command/`

- `Command` interface (`execute`, `undo`, `getLabel`, `getTarget`) with
  `AddLookupValueCommand`, `UpdateLookupValueCommand`, `DeleteLookupValueCommand`.
- `CommandHistory` is the invoker: an undo stack and a redo stack (a new edit clears
  redo). `LookupService` runs every lookup edit through it.
- **Demo:** Admin → Lookup tables → add "Hamster" → **↩ Undo** removes it, **↪ Redo**
  brings it back. Hovering a button shows what it will undo (`GET /api/lookups/history`).

### 9 · Adapter — `shelter/patterns/adapter/`

- **Adaptee:** `LegacyBankSystem` — an old bank SDK we "cannot change": amounts in
  piasters, banks as short codes (`NBE`, `CIB`…), numeric result codes.
- **Target:** `BankGateway` — what our code wants: bank name, account, amount in EGP.
- **Adapter:** `LegacyBankAdapter` converts EGP → piasters and names → codes, and turns
  result codes into readable errors. `BankTransferPayment` (a **Strategy**) pays through
  the gateway; `BankTransferPaymentFactory` injects the adapter.
- **Demo:** donate by *Bank transfer* → the confirmation shows a bank transaction id
  (`TRX-NBE-700001`); account `0000000000` is refused with *"invalid account number"*.

### 10 · Iterator — `shelter/patterns/iterator/`

- Aggregate `AnimalCollection` / `ShelterAnimalCollection`
  (`ShelterModel.getAnimalCollection()`); iterators `ShelterAnimalIterator` (all) and
  `FilteredAnimalIterator` (only animals accepted by an `AnimalFilter`, e.g.
  `available().and(bySpecies("Dog"))`).
- Used by the available-animals API, the adopter Browse filters, the social-media
  "post available animals" outreach and the animal report.
- **Demo:** Adopter → Browse pets → choose *Cat* — the server returns only cats
  (`GET /api/animals/available?species=Cat&health=All`).

### 11 · Façade — `shelter/patterns/facade/ShelterFacade.java`

- One entry point to the whole system: it creates the model and database singletons,
  the four factory families and the eight services, and loads or seeds the data.
- `Main` is three lines (`new ShelterFacade()`, `start()`, `WebServer.start(shelter)`),
  and `WebServer` asks the façade for each service instead of wiring them itself.

### 12 · Template Method — `shelter/patterns/template/`

- **Adoption:** `AdoptionProcess.complete()` (final) runs check availability → verify
  adopter → prepare animal → hand over → notify. `StandardAdoptionProcess` needs a
  contact; `SpecialAdoptionProcess` (animals not *Healthy* or with special needs) needs
  a phone number, records a final vet check-up and sends a follow-up message.
  `PendingState.approve()` runs the process chosen by `AdoptionProcesses.forAnimal()`.
- **Care:** `AnimalCareProcess.careFor()` (final) records the care, updates health
  (medical care moves *Sick/Injured* → *Recovering*) and adds a tip from the species
  subclass (`DogCareProcess`, `CatCareProcess`, `GeneralCareProcess`).
- **Demo:** approve Rocky (special needs) → his care history gains a *Vet check-up* and
  the adopter gets the follow-up message; record *Medicine* for a sick cat → it becomes
  *Recovering* and the toast shows the cat tip.

### 13 · Proxy — `shelter/patterns/proxy/`

- Subject `AnimalOperations`, real subject `RealAnimalOperations`.
- `ProtectiveAnimalProxy` (**protection proxy**): anyone may view, admins and
  volunteers may record care, only admins may change details — otherwise HTTP 403.
- `AnimalProxy` (**virtual proxy**): created with just an ID and looks the animal up
  only when first used, so a refused call never touches the data.
- `AnimalService` edits and records care through
  `new ProtectiveAnimalProxy(new AnimalProxy(id, …), currentUser)`.
- **Demo:** as a Donor, `POST /api/animals/1/care` → *"Access denied: only admins and
  volunteers can record care."*

## 👥 User Roles & Screens

| Role | Route | Screens |
|---|---|---|
| Visitor | `/` , `/login`, `/signup` | Landing with live pet gallery · Login · Signup (Adopter/Donor + channel picker) |
| **Admin** | `/admin` | Dashboard · Animals · Users · Adoptions · Donations · Events · Lookup tables · Communication · Reports |
| **Adopter** | `/adopter` | Browse pets (filters + detail modal) · Adoption wizard · My requests (status timeline) |
| **Donor** | `/donor` | Donate (strategy-driven form) · My donations (history, receipts, tax statement) |
| **Volunteer** | `/volunteer` | My events (assignments + registrations) · Animals & care · Hours & certificate |
| Everyone (logged in) | `/profile`, `/notifications` | Profile + channel settings · Notification inbox grouped by channel |

The sidebar menu is generated per role; client routes are guarded by role
(`RequireRole` in `frontend/src/App.jsx`) **and** every API endpoint re-checks the
session server-side.

## 🌟 Features

### Authentication
- Email + password login; session kept in an `HttpOnly` cookie (`SID`), 7-day expiry
- Public signup creates **Adopter** and **Donor** only; duplicate emails rejected
  everywhere; notification-channel multi-select at signup and in settings

### Admin
- **Dashboard** — stat cards, pending-adoption queue with quick approve/reject,
  upcoming events, donations-by-type chart
- **Animals** — gallery with status/health badges, search, add/edit drawer, care-record
  panel, delete blocked while adoption requests exist
- **Users** — role tabs + search, add-user form driven by role factories, guarded
  deletes, volunteer hours + certificate generation
- **Adoptions** — expandable Decorator package details, approve (Pending-only, animal
  must be Available) / reject / delete; the animal flips to *Adopted* automatically
- **Donations** — history with receipts; new donation on behalf of any donor; the
  selected payment strategy renders its own fields; yearly tax statements
- **Events** — create; register users (ticket `EVT{id}-U{userId}`); assign volunteers
  with skill-matched recommendations; attendance; reminders; cancellation with
  notifications
- **Lookup tables** — add/edit/delete values (duplicate-safe)
- **Communication** — direct message (any channel), role broadcast, channel-subscriber
  broadcast, custom social post, one-click posting of every available animal
- **Reports** — animals by status (pie), donations by type (bar), care quantities,
  attendance rate, adoption fees, volunteer totals

### Adopter
- Browse + filter available pets, detail modal
- Adoption wizard: pick add-ons → live package description + total (Decorator)
- My requests with status timeline (Pending → Approved/Rejected)
- Profile editing; per-channel notification inbox

### Donor
- Donate money (payment-strategy form) or in-kind items (estimated value)
- Automatic receipt; donation history; yearly tax statement with money vs in-kind totals

### Volunteer
- Assigned events and tasks; register for open events (gets a ticket)
- Record care/resources for animals
- Log hours; generate the volunteer certificate

## 🔌 REST API Reference

Base URL: `http://localhost:8080/api` — all bodies and responses are JSON.
Authentication: the `SID` cookie set by login. Errors always look like
`{"error": "message"}`.

**Status codes:** `400` invalid input · `401` not logged in / bad credentials ·
`403` wrong role · `404` not found · `409` conflicts with current data · `500`
unexpected server error.

### Auth
| Method & path | Access | Purpose |
|---|---|---|
| `POST /auth/login` | public | `{email, password}` → user + `SID` cookie |
| `POST /auth/signup` | public | `{role, name, email, phone, channels[], password}` (Adopter/Donor only) |
| `POST /auth/logout` | any | Invalidates the session |
| `GET /auth/me` | any | Current user or `401` |

### Options (drives all frontend forms)
| Method & path | Access | Purpose |
|---|---|---|
| `GET /options` | logged in | Channels, roles, home types, payment methods, adoption add-ons, skills, statuses, lookup values — straight from the factories |

### Animals
| Method & path | Access | Purpose |
|---|---|---|
| `GET /animals` | logged in | All animals |
| `GET /animals/available` | **public** | Pets for the landing page / browse; optional `?species=&health=` filters (Iterator) |
| `GET /animals/{id}` | logged in | One animal |
| `POST /animals` | admin | Add (species must exist in the lookup, age 0–40) |
| `PUT /animals/{id}` | admin | Update (only provided fields change; through the Proxy) |
| `DELETE /animals/{id}` | admin | Delete (blocked if adoption requests exist) |
| `POST /animals/{id}/care` | admin, volunteer | Record care `{item, quantity}` (1–1000); Proxy checks the role, Template Method returns a `message` |
| `GET /animals/{id}/care` | logged in | Care history |

### Users
| Method & path | Access | Purpose |
|---|---|---|
| `GET /users?role=` | admin | All users, optionally filtered by role |
| `GET /users/{id}` | admin, self | One user (never includes the password hash) |
| `POST /users` | admin | Add any role via the user factories |
| `PUT /users/{id}` | admin | Update (partial) |
| `DELETE /users/{id}` | admin | Delete (blocked by donation/adoption records; detaches from events) |
| `POST /users/{id}/hours` | admin | Log volunteer hours `{hours}` |
| `GET /users/{id}/certificate` | admin, self | Volunteer certificate text |
| `PUT /me/profile` | logged in | Self-service profile update (validated, unique email) |
| `GET /me/notifications` | logged in | Own notification history `{email[], sms[], social[]}` |

### Donations
| Method & path | Access | Purpose |
|---|---|---|
| `GET /payment-details?method=` | logged in | The fields the payment Strategy requires |
| `GET /donations` | admin | All donations (incl. donor name) |
| `GET /donations/mine` | donor | Own history + total |
| `GET /donations/{id}` | admin | One donation |
| `POST /donations` | admin (any donor), donor (self) | Money: `{type:"Money", amount, paymentMethod, details[]}` · in-kind: `{type, amount}` — receipt + Observer notifications in the response |
| `PUT /donations/{id}` | admin | Update amount/type (adjusts donor total) |
| `DELETE /donations/{id}` | admin | Delete (reverses donor total) |
| `GET /donations/{id}/receipt` | admin, owner | Receipt text |
| `GET /donors/{id}/history` | admin, self | Donor history + total |
| `GET /donors/{id}/tax-statement` | admin, self | Current-year statement with totals |

### Events
| Method & path | Access | Purpose |
|---|---|---|
| `GET /events` · `GET /events/{id}` | logged in | List / detail (registered & attended IDs, assignments) |
| `GET /events/{id}/registrations` | admin | Registered users with tickets + attendance state |
| `GET /events/{id}/recommended-volunteers` | admin | Skill-matched volunteers first, others second |
| `POST /events` | admin | Create (capacity 1–10000, skill from lookup or "Any") |
| `PUT /events/{id}` | admin | Update (notifies all registered — Observer) |
| `DELETE /events/{id}` | admin | Cancel (notifies everyone, then deletes) |
| `POST /events/{id}/register` | logged in | Self-register; admin may pass `{userId}` — returns ticket |
| `POST /events/{id}/assignments` | admin | `{volunteerId, task}` — attaches + notifies the volunteer |
| `POST /events/{id}/attendance` | admin | `{userId}` marks attended |
| `POST /events/{id}/reminder` | admin | Reminder notification to all registered |

### Adoptions
| Method & path | Access | Purpose |
|---|---|---|
| `GET /adoptions` | admin | All requests (with package description + cost) |
| `GET /adoptions/mine` | adopter | Own requests |
| `GET /adoptions/{id}` | admin, owner | One request |
| `POST /adoptions/package-preview` | logged in | `{addOns[]}` → Decorator description + cost (no request created) |
| `POST /adoptions` | adopter (self), admin (with `adopterId`) | `{animalId, addOns[]}` — animal must be Available |
| `POST /adoptions/{id}/approve` | admin | Pending-only; animal must be Available; sets animal to Adopted + notifies adopter |
| `POST /adoptions/{id}/reject` | admin | Pending-only; notifies adopter |
| `DELETE /adoptions/{id}` | admin | Delete request |

### Lookup tables
| Method & path | Access | Purpose |
|---|---|---|
| `GET /lookups` · `GET /lookups/{table}` | logged in | All tables / one table's values |
| `POST /lookups/{table}/values` | admin | `{value}` add (duplicate-safe) |
| `PUT /lookups/{table}/values/{index}` | admin | `{value}` update (0-based index) |
| `DELETE /lookups/{table}/values/{index}` | admin | Remove value |
| `GET /lookups/history` | admin | Undo/redo availability and labels (Command) |
| `POST /lookups/undo` · `POST /lookups/redo` | admin | Undo / redo the latest lookup edit (Command) |

### Reports & Communication
| Method & path | Access | Purpose |
|---|---|---|
| `GET /reports` | admin | All six impact reports as structured data |
| `POST /communication/users/{userId}` | admin | `{channel, message}` direct message |
| `POST /communication/roles` | admin | `{role, message}` broadcast (each user's preferred channels) |
| `POST /communication/channels` | admin | `{channel, message}` broadcast to subscribers |
| `POST /communication/posts` | admin | `{message}` custom social post + notify subscribers |
| `POST /communication/available-animals` | admin | One public post per available animal |

## 🚀 Getting Started

> ⚡ **Step-by-step guide with troubleshooting:** [`docs/RUN_STEPS.md`](docs/RUN_STEPS.md)

### Prerequisites

- JDK 17+ (`javac` on your `PATH`) — the backend has **no other dependencies**
- Node.js 20+ with npm — only for building/developing the frontend

### Build and Run (production mode)

```bash
# 1) build the frontend (first time, or after frontend changes)
cd frontend && npm install && npm run build && cd ..

# 2) compile + run the server
javac -d out $(find shelter -name "*.java" -print)
java -cp out shelter.Main
```

Open **http://localhost:8080** — the Java server serves both the UI and the API.

### Frontend development mode (hot reload)

```bash
java -cp out shelter.Main        # terminal 1 — API on :8080
cd frontend && npm run dev       # terminal 2 — Vite dev server on :5173
```

Open http://localhost:5173 — `/api` requests are proxied to the Java server, so the
session cookie and CORS are handled for you.

## 🔑 Demo Accounts

Seeded by `SampleData` only on the very first run (when `data/` does not exist yet).
Afterwards everything loads from `data/users.json`.

Password for **all** demo accounts: **`demo1234`**

| Role | Name | Email |
|------|------|-------|
| Admin | Ahmed | `ahmed@shelter.org` |
| Donor | Seif | `seif@mail.com` |
| Volunteer | Moaz | `moaz@mail.com` |
| Adopter | Patrick | `patrick@mail.com` |

## 💾 Data Files

All files live in `data/` and are rewritten atomically after every successful
operation.

| File | Contents |
|---|---|
| `users.json` | Accounts: id, role, contact info, `passwordHash`, preferred channels, per-channel notification histories, role extras |
| `animals.json` | Animals with species, breed, age, health, shelter status, needs and full care records |
| `donations.json` | Donations referencing donors by `donorId`, with amount, type, masked payment reference and date |
| `events.json` | Events with capacity, required skill, registered/attended user IDs and volunteer assignments |
| `adoptions.json` | Requests referencing adopter/animal by ID plus the **add-on names** (the Decorator chain is rebuilt from these on load) |
| `lookups.json` | The five reference tables (Species, Volunteer skills, Event categories, Donation types, Care and resource types) |

**Backup / reset:**

```bash
mv data data-backup                   # back up; next start re-seeds fresh sample data
rm -rf data && mv data-backup data    # restore later (server stopped)
```

## 🔒 Security

- Passwords stored only as SHA-256 hashes; comparison uses constant-time
  `MessageDigest.isEqual`; the plaintext `char[]` is wiped after use
- API responses never include the password hash (`ModelMaps.userToPublicMap`)
- Sessions: 24 random bytes, stored server-side, sent as an `HttpOnly`,
  `SameSite=Lax` cookie — not readable from JavaScript
- Authorization is enforced **server-side on every endpoint** (role + ownership
  checks), independent of the UI's route guards
- CORS is only opened for the Vite dev server (`localhost:5173`); production is
  same-origin
- Known limitation (documented on purpose): the hash is **unsalted** — upgrading to a
  salted KDF (bcrypt/PBKDF2) would invalidate existing stored hashes and is left as
  future work

## 📁 Project Structure

```text
shelter/
  Main.java                 Entry point: starts the ShelterFacade, then the web server
  model/                    Entities (User hierarchy, Animal, Donation, Event, AdoptionRequest,
                            LookupTable, CareRecord, VolunteerAssignment), SampleData, Validator
  database/
    Json.java               Hand-rolled JSON reader/writer (no library)
    JsonDatabase.java       Singleton file store (save/load of the six data files)
    ModelMaps.java          Shared model ↔ JSON mapping for files AND API responses
  service/                  Business rules, view-agnostic:
    AnimalService  UserService  DonationService  EventService
    AdoptionService  LookupService  ReportService  CommunicationService
    ServiceUtil.java          Shared request-validation helpers
  web/                      HTTP layer:
    WebServer.java            HttpServer bootstrap, static files, CORS, error mapping
    Router.java               "METHOD /path/{param}" matcher
    Ctx.java                  Per-request helper (body, params, cookies, user, JSON out)
    Sessions.java             Cookie-session store
    ApiError.java             HTTP-status error type
    AuthRoutes … OptionRoutes One route class per domain (10 files)
  patterns/
    factory/user/             AbstractUserFactory + 4 role factories
    factory/strategy/         Payment + notification abstract factories + 7 factories
    factory/decorator/        AbstractPackageAddonFactory + 4 add-on factories
    strategy/                 PaymentStrategy + 4 payments, NotificationStrategy +
                              3 channels, NotificationService (context), SocialMediaNotification
    decorator/                AdoptionPackage, BasicAdoption, PackageDecorator + 4 decorators
    observer/                 Observer + Subject interfaces
    state/                    AdoptionState + Pending / Approved / Rejected states
    command/                  Command, CommandHistory + add / update / delete lookup commands
    adapter/                  BankGateway, LegacyBankAdapter, LegacyBankSystem
    iterator/                 AnimalCollection, AnimalIterator, filtered iterator, AnimalFilter
    facade/                   ShelterFacade (one entry point to the whole system)
    template/                 AdoptionProcess (standard/special), AnimalCareProcess (dog/cat/general)
    proxy/                    AnimalOperations, RealAnimalOperations, AnimalProxy, ProtectiveAnimalProxy

frontend/
  index.html  vite.config.js  package.json
  src/
    main.jsx  App.jsx        Router with per-role guards
    index.css                Tailwind + warm-shelter theme tokens
    api/client.js            fetch wrapper (credentials, JSON, errors)
    context/                 AuthContext (session) · ToastContext (popups)
    components/              UI kit: Button, Card, Badge, StatCard, Modal, Drawer,
                             Tabs, DataTable, AnimalCard, Layout (sidebar + topbar)
    pages/                   Landing, Login, Signup
                             admin/ (9 screens)  adopter/ (3)  donor/ (2)
                             volunteer/ (3)      shared/ (Profile, Notifications)

data/                        JSON persistence (created on first run)
docs/                        RUN_STEPS.md · implementation-plan.md · screenshots/ · task document
```

## 🤝 Team Workflow & Git

| Branch | Contents |
|---|---|
| `main` | The current **web application** |
| `swing-version` | Frozen archive of the original Java Swing desktop app |

- Work on feature branches and open pull requests into `main`
- `frontend/node_modules/` and `frontend/dist/` are git-ignored — teammates run
  `npm install` + `npm run build` once locally
- The backend still compiles with plain `javac`; no Maven/Gradle required

## 📚 Documentation

- [`docs/RUN_STEPS.md`](docs/RUN_STEPS.md) — quick-start run guide + troubleshooting table
- [`docs/implementation-plan.md`](docs/implementation-plan.md) — historical checklist of the Swing phase
- [`docs/Major Task SP 2026.docx`](docs/Major%20Task%20SP%202026.docx) — the course task description

---

<div align="center">

**Built with ❤️ (and thirteen design patterns) by the PawKind team**

Singleton · Factory Method · Strategy · Decorator · Observer · MVC ·
State · Command · Adapter · Iterator · Façade · Template Method · Proxy

</div>
