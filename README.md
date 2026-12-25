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
- **12 GoF design patterns + MVC, working for real** — Singleton, Factory Method + DI, Strategy, Decorator, Observer, State, Iterator, Facade, Protection Proxy, Template Method, Command, Adapter, and MVC (see the [pattern guide](#-design-patterns))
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

### 1 · Singleton — `shelter/model/ShelterModel.java`, `shelter/database/JsonDatabase.java` ([diagram](docs/diagram/seperated_diagrams/patterns/singleton.pdf))

- Private constructor + `getInstance()`; the whole JVM shares one data store and one
  file-persistence object.
- `ShelterModel` holds five `LinkedHashMap`s (users, animals, donations, events,
  adoptions) plus the five lookup tables and ID generators.
- **Demo:** data written through the API survives a server restart — the same
  `JsonDatabase` singleton wrote and reloads the files.

### 2 · Factory Method + Dependency Injection — `shelter/patterns/factory/user/` ([diagram](docs/diagram/seperated_diagrams/patterns/factory-method.pdf))

- Creator: `AbstractUserFactory` (`createUser` final workflow calling `createUserInstance`) · Concrete Creators: `AdminUserFactory`, `AdopterUserFactory`, `DonorUserFactory`, `VolunteerUserFactory`.
- Built once in `Main.java` and **injected** into `JsonDatabase.load()`, `UserService`, `CommunicationService`, and `AuthRoutes`.
- Public signup is restricted to the Adopter and Donor factories (`AuthenticationService`).

### 3 · Strategy — `shelter/patterns/strategy/` ([diagram](docs/diagram/seperated_diagrams/patterns/strategy.pdf))

- **Payments:** `PaymentStrategy` (`getRequiredDetails`, `isValidDetail`, `pay`, `getReference`) with `CashPayment`, `CardPayment`, `BankTransferPayment`, and `ChequePayment`, coordinated by `PaymentProcessor`. The donation form asks `GET /api/payment-details` which fields the chosen strategy needs and masks stored references (`Card ****1111`).
- **Notifications:** `NotificationStrategy` (`send`) with `EmailNotification`, `SMSNotification`, and `SocialMediaNotification`, swapped at runtime by `NotificationService`.

### 4 · Decorator — `shelter/patterns/decorator/` ([diagram](docs/diagram/seperated_diagrams/patterns/decorator.pdf))

- Component: `AdoptionPackage` (`getCost`, `getDescription`) · Concrete Component: `BasicAdoption` (base fee **500 EGP**) · Decorator: `PackageDecorator` · Concrete Decorators: `VaccinationDecorator` (+300), `MicrochipDecorator` (+200), `NeuteringDecorator` (+400), `StarterKitDecorator` (+250).
- `AddOns.build()` wraps `BasicAdoption` with each selected decorator; `JsonDatabase` rebuilds the same chain from the saved add-on names on load.
- **Demo:** tick add-ons in the adoption wizard — description and total update live via `POST /api/adoptions/package-preview`.

### 5 · Observer — `shelter/patterns/observer/` ([diagram](docs/diagram/seperated_diagrams/patterns/observer.pdf))

- `Subject` (`attach`, `detach`, `notifyObservers`) is implemented by `DonationCenter` (long-lived shelter subject for donation alerts) and `Event` (registered users); `Observer` (`update`) is implemented by every `User`.
- `User.update()` delivers real-time alerts exclusively into the user's **In-app** inbox, cleanly separated from Strategy channel messages (`Email`, `SMS`, `Social media`).

### 6 · State — `shelter/patterns/state/` ([diagram](docs/diagram/seperated_diagrams/patterns/state.pdf))

- Context: `AdoptionRequest` · State: `AdoptionState` · Concrete States: `PendingState`, `ApprovedState`, `RejectedState`, `CompletedState`.
- Transitions (`Pending → Approved → Completed` or `Pending → Rejected`) are enforced inside the state classes themselves, eliminating status conditionals in `AdoptionService`. Saved status text is restored via `AdoptionStates.fromName()`.

### 7 · Iterator — `shelter/patterns/iterator/` ([diagram](docs/diagram/seperated_diagrams/patterns/iterator.pdf))

- Aggregate: `AnimalAggregate` / `AnimalCollection` (encapsulates a private `Animal[]`) · Iterator: `AnimalIterator` · Concrete Iterators: `AllAnimalsIterator` and `AvailableAnimalsIterator`.
- Used in `ReportService`, `AnimalService`, and `CommunicationService` to traverse all or only available animals uniformly without exposing storage details.

### 8 · Facade — `shelter/patterns/facade/` ([diagram](docs/diagram/seperated_diagrams/patterns/facade.pdf))

- `DonationFacade.donate()` hides the multi-step donation subsystem (`PaymentProcessor`, `ShelterModel`, `Donation`, `DonationCenter`, `NotificationService`, `JsonDatabase`) behind one call used by `DonationService`.

### 9 · Protection Proxy — `shelter/patterns/proxy/` ([diagram](docs/diagram/seperated_diagrams/patterns/proxy.pdf))

- Subject: `AnimalRecord` · RealSubject: `Animal` · Proxy: `ProtectiveAnimalProxy`.
- `AnimalService.update()` interacts through `ProtectiveAnimalProxy`: Admins may update all fields, Volunteers may update only `healthStatus` and `needs`, and Adopters/Donors are denied (`SecurityException` → HTTP `403`).

### 10 · Template Method — `shelter/patterns/template/` ([diagram](docs/diagram/seperated_diagrams/patterns/template-method.pdf))

- AbstractClass: `AnimalCareTemplate` locks the 4-step workflow (`examine` → `provideTreatment` → `provideFood` → `updateHealthStatus`) in `public final careForAnimal(Animal)`; the four steps are `protected`, so only the template method can run them.
- ConcreteClasses: `DogCare`, `CatCare`, `GeneralCare`. Exposed via `POST /api/animals/{id}/care-routine` for Admins and Volunteers.

### 11 · Command — `shelter/patterns/command/` ([diagram](docs/diagram/seperated_diagrams/patterns/command.pdf))

- Command: `AdminCommand` · ConcreteCommands: `AddLookupValueCommand`, `RenameLookupValueCommand`, `RemoveLookupValueCommand` · Receiver: `LookupTable` · Invoker: `AdminInvoker`.
- Powers `LookupService` edits with in-memory history (`GET /api/lookups/history`) and undo (`POST /api/lookups/undo`).

### 12 · Adapter — `shelter/patterns/adapter/` ([diagram](docs/diagram/seperated_diagrams/patterns/adapter.pdf))

- Target: `AnimalListingPublisher` · Adapter: `PetPortalAdapter` · Adaptee: `PetPortalApi` · Client: `CommunicationService`.
- Adapts shelter `Animal` records into external listing calls (`uploadListing(title, description, tags)`) when publishing available animals via `POST /api/communication/available-animals`.

### 13 · MVC

| Part | Where |
|---|---|
| **Model** | `shelter/model/` (entities, `Validator`), `shelter/service/` (business operations), `shelter/database/` (persistence) |
| **View** | `frontend/` — the React SPA (plus the JSON responses themselves) |
| **Controller** | `shelter/web/` — routes translate HTTP requests into service calls |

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
| `GET /animals/available` | **public** | Pets for the landing page / browse |
| `GET /animals/{id}` | logged in | One animal |
| `POST /animals` | admin | Add (species must exist in the lookup, age 0–40) |
| `PUT /animals/{id}` | admin, volunteer (Proxy) | Update (Admins: all fields; Volunteers: `healthStatus` & `needs` via `ProtectiveAnimalProxy`) |
| `DELETE /animals/{id}` | admin | Delete (blocked if adoption requests exist) |
| `POST /animals/{id}/care` | admin, volunteer | Record care `{item, quantity}` (1–1000) |
| `POST /animals/{id}/care-routine` | admin, volunteer | Run species care routine (Template Method: `DogCare` / `CatCare` / `GeneralCare`) |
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
| `POST /adoptions/{id}/approve` | admin | Pending-only (State); animal must be Available; sets animal to Adopted + notifies adopter |
| `POST /adoptions/{id}/reject` | admin | Pending-only (State); notifies adopter |
| `POST /adoptions/{id}/complete` | admin | Approved-only (State); marks adoption Completed + notifies adopter |
| `DELETE /adoptions/{id}` | admin | Delete request |

### Lookup tables
| Method & path | Access | Purpose |
|---|---|---|
| `GET /lookups` · `GET /lookups/{table}` | logged in | All tables / one table's values |
| `GET /lookups/history` | admin | In-memory Command history (newest first) |
| `POST /lookups/undo` | admin | Undo the newest lookup change (Command) |
| `POST /lookups/{table}/values` | admin | `{value}` add (duplicate-safe, Command) |
| `PUT /lookups/{table}/values/{index}` | admin | `{value}` update (0-based index, duplicate-safe, Command) |
| `DELETE /lookups/{table}/values/{index}` | admin | Remove value (Command) |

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
  Main.java                 Entry point: builds the factory lists, loads data, starts the web server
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
    adapter/                  AnimalListingPublisher, PetPortalAdapter, PetPortalApi
    command/                  AdminCommand, AdminInvoker, Add/Rename/RemoveLookupValueCommand
    decorator/                AdoptionPackage, BasicAdoption, PackageDecorator + 4 decorators, AddOns
    facade/                   DonationFacade
    factory/user/             AbstractUserFactory + 4 role factories
    iterator/                 AnimalAggregate, AnimalCollection, AnimalIterator + 2 iterators
    observer/                 Observer, Subject, DonationCenter
    proxy/                    AnimalRecord, ProtectiveAnimalProxy
    state/                    AdoptionState, AdoptionStates + 4 concrete states
    strategy/                 PaymentStrategy + PaymentProcessor, NotificationStrategy +
                              NotificationService
    template/                 AnimalCareTemplate, DogCare, CatCare, GeneralCare
tests/                        Focused & end-to-end Java verification tests (zero dependencies)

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
docs/
  report/                    52-page LaTeX technical report (report.tex · report.pdf · figures/)
  diagram/
    core/                    Unified core domain + all 12 GoF patterns diagram (all-patterns-core.*)
    seperated_diagrams/      4-page breakdown (class-diagram.pdf, page1–page4) + patterns/ (12 standalone pattern diagrams)
    extra_diagrams/          Full-system unified diagrams (all-patterns-diagram.*, all-patterns-diagram-labeled.*)
  screenshots/               Web UI screenshots
  RUN_STEPS.md               Quick-start guide & troubleshooting
  client-requirements.pdf    Stakeholder requirements document
  Major Task SP 2026.docx    Course task specification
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

- [`docs/report/report.pdf`](docs/report/report.pdf) — full 52-page LaTeX technical project report (`docs/report/report.tex` + dedicated strict UML 2.5 figures)
- [`docs/diagram/core/all-patterns-core.pdf`](docs/diagram/core/all-patterns-core.pdf) — unified strict UML 2.5 class diagram combining all 12 GoF design patterns and the core domain model (`all-patterns-core.drawio`)
- [`docs/diagram/seperated_diagrams/class-diagram.pdf`](docs/diagram/seperated_diagrams/class-diagram.pdf) — 4-page breakdown UML 2.5 class diagram (`page1-core` through `page4-phase2` `.drawio` & `.pdf`)
- [`docs/diagram/seperated_diagrams/patterns/`](docs/diagram/seperated_diagrams/patterns/) — 12 standalone per-pattern strict UML 2.5 diagrams (`.drawio` & `.pdf` for Singleton, Factory Method, Strategy, Decorator, Observer, State, Iterator, Facade, Protection Proxy, Template Method, Command, and Adapter)
- [`docs/diagram/extra_diagrams/all-patterns-diagram.pdf`](docs/diagram/extra_diagrams/all-patterns-diagram.pdf) & [`all-patterns-diagram-labeled.pdf`](docs/diagram/extra_diagrams/all-patterns-diagram-labeled.pdf) — full-system unified diagrams including service, route, and view layers
- [`docs/client-requirements.pdf`](docs/client-requirements.pdf) — stakeholder requirements document
- [`docs/RUN_STEPS.md`](docs/RUN_STEPS.md) — quick-start run guide + troubleshooting table
- [`docs/Major Task SP 2026.docx`](docs/Major%20Task%20SP%202026.docx) — the course task description

---

<div align="center">

**Built with ❤️ (and 12 design patterns + MVC) by the PawKind team**

Singleton · Factory Method · Strategy · Decorator · Observer · State · Iterator · Facade · Proxy · Template Method · Command · Adapter · MVC

</div>
