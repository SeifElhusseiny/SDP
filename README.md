# 🐾 PawKind Shelter System

A Java animal-shelter management **web application**, built as a Software Design
Patterns project. It supports adoption workflows, donations, events, volunteer
management, communication and shelter reporting — all organized around classic
object-oriented design patterns.

The UI is a **React single-page application** (HTML/CSS/JavaScript with Tailwind CSS).
The backend is **plain Java** running on the JDK's built-in HTTP server
(`com.sun.net.httpserver`) — the project downloads **no libraries at all** and the Java
side compiles with a single `javac` command. Data is persisted as human-readable JSON
files.

> 🖥️ The original Java Swing desktop version is preserved forever on the
> [`swing-version`](https://github.com/SeifElhusseiny/SDP/tree/swing-version) branch.

---

## Table of Contents

1. [Technologies](#technologies)
2. [Overview](#overview)
3. [Architecture](#architecture)
4. [Design Patterns](#design-patterns)
5. [User Roles & Screens](#user-roles--screens)
6. [Features](#features)
7. [REST API Reference](#rest-api-reference)
8. [Getting Started](#getting-started)
9. [Demo Accounts](#demo-accounts)
10. [Data Files](#data-files)
11. [Security](#security)
12. [Project Structure](#project-structure)
13. [Team Workflow & Git](#team-workflow--git)
14. [Documentation](#documentation)

---

## Technologies

| Layer | Technology | Why |
|---|---|---|
| Backend | Java 17+ (JDK built-in `HttpServer`) | Zero dependencies, plain `javac`, fully transparent code |
| API style | REST + JSON, cookie sessions | Simple, stateless frontend, works with `fetch` |
| Frontend | React 19 + Vite 7 | Component model, instant dev server |
| Styling | Tailwind CSS 4 | Utility classes, custom warm-shelter theme |
| Routing (SPA) | React Router 7 | Role-guarded client-side routes |
| Charts | Recharts | Dashboard and report visualisations |
| Persistence | Hand-rolled JSON reader/writer (`shelter/database/Json.java`) | No JSON library needed; files stay readable |

## Overview

All data lives in JSON files under `data/`. The REST API is mounted under `/api/*`.
In production the **same Java server** serves both the API and the built frontend, so
one command runs the whole application on `http://localhost:8080`.

**One request, end to end** — what happens when an adopter submits a request with
add-ons in the wizard:

```text
1. React wizard calls  POST /api/adoptions  {"animalId":5, "addOns":["Vaccination"]}
2. Router.java matches the route and fills {id} path params
3. Ctx.java reads the JSON body, checks the session cookie → logged-in Adopter
4. AdoptionService.create():
     - validates the animal is Available
     - DECORATOR: wraps BasicAdoption with each add-on factory
     - ShelterModel.addAdoption() + JsonDatabase.save()   (persisted immediately)
5. The enriched request (package description + cost) returns as JSON (HTTP 201)
6. The frontend shows a success toast and refreshes "My requests"
```

## Architecture

The system keeps a clean separation: the **model, patterns and services never import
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

Every mutating service call saves to JSON immediately — there is no separate
"save button"; refreshing or restarting never loses confirmed operations.

## Design Patterns

This is the heart of the project. Each pattern is listed with **where it lives** and
**how to demonstrate it in the running app** (handy for a viva or grading session).

### 1. Singleton — `shelter/model/ShelterModel.java`, `shelter/database/JsonDatabase.java`

- Private constructor + `getInstance()`; the whole JVM shares one data store and one
  file persistence object.
- `ShelterModel` holds five `LinkedHashMap`s (users, animals, donations, events,
  adoptions) plus the five lookup tables and ID generators.
- **Demo:** every part of the app sees the same data; data written by the API survives
  a server restart because the same `JsonDatabase` instance wrote the files.

### 2. Factory Method + Dependency Injection — `shelter/patterns/factory/`

Four factory families, all built once in `Main.java` and **injected** (constructor
parameters) into services, routes and the JSON loader:

| Family | Abstract factory | Concrete factories | Used for |
|---|---|---|---|
| Users | `AbstractUserFactory` | `AdminUserFactory`, `AdopterUserFactory`, `DonorUserFactory`, `VolunteerUserFactory` | Signup, admin add-user, loading users from JSON |
| Payments | `AbstractPaymentFactory` | `CashPaymentFactory`, `CardPaymentFactory`, `BankTransferPaymentFactory`, `ChequePaymentFactory` | The donation form and payment execution |
| Notifications | `AbstractNotificationFactory` | `EmailNotificationFactory`, `SMSNotificationFactory`, `SocialMediaNotificationFactory` | Channel lists, sending, notification histories |
| Adoption add-ons | `AbstractPackageAddonFactory` | `VaccinationAddonFactory`, `MicrochipAddonFactory`, `NeuteringAddonFactory`, `StarterKitAddonFactory` | The adoption wizard and package rebuilding |

- **Demo:** `GET /api/options` returns the channel / payment / add-on lists **from the
  factory objects themselves** — the React forms (signup, donate, adoption wizard)
  are literally generated from the factories.
- Public signup is restricted to the Adopter/Donor factories (`AuthenticationService`).

### 3. Strategy — `shelter/patterns/strategy/`

- **Payments:** interface `PaymentStrategy` (`getRequiredDetails`, `isValidDetail`,
  `pay`, `getReference`) with four interchangeable implementations. The donation form
  asks the chosen strategy which fields it needs (`GET /api/payment-details`) and
  validates each field through it — Cash needs nothing, Card demands a 16-digit
  number, and the saved reference is masked (`Card ****1111`).
- **Notifications:** interface `NotificationStrategy` (`send`) with Email / SMS /
  Social-media implementations; `NotificationService` is the Context that can swap
  strategies at runtime.
- **Demo:** choose *Card* vs *Cash* in the donate form — the form fields and the
  validation change per strategy.

### 4. Decorator — `shelter/patterns/decorator/`

- Component: `AdoptionPackage` (`getCost`, `getDescription`); Concrete component:
  `BasicAdoption` (base fee **500 EGP**); Decorator: `PackageDecorator`; Concrete
  decorators: `VaccinationDecorator`, `MicrochipDecorator`, `NeuteringDecorator`,
  `StarterKitDecorator`.
- `AdoptionService` wraps `BasicAdoption` with each selected add-on; `JsonDatabase`
  rebuilds the same chain from the saved add-on names on every load.
- **Demo:** tick add-ons in the adoption wizard — the description and total update
  live via `POST /api/adoptions/package-preview` (e.g. Basic + Vaccination = 800 EGP).

### 5. Observer — `shelter/patterns/observer/`

- `Subject` (`attach`, `detach`, `notifyObservers`) is implemented by `Event` and
  `Donation`; `Observer` (`update`) is implemented by every `User`.
- When a donation arrives, the donor and all Admins are attached and notified. When an
  event changes/cancels or a reminder is sent, every registered user is notified. Each
  `User.update()` re-dispatches the message through the **Strategy** for each of their
  preferred channels and archives it in per-channel history lists.
- **Demo:** approve an adoption request as Admin → log in as the adopter → the
  approval appears in their 🔔 Notifications page under SMS/Social (whatever channels
  they prefer).

### 6. MVC

| Part | Where |
|---|---|
| **Model** | `shelter/model/` (entities, `Validator`), `shelter/service/` (business operations), `shelter/database/` (persistence) |
| **View** | `frontend/` — the React SPA (plus the JSON responses themselves) |
| **Controller** | `shelter/web/` — routes translate HTTP requests into service calls |

## User Roles & Screens

| Role | Route | Screens |
|---|---|---|
| Visitor | `/` , `/login`, `/signup` | Landing with live pet gallery · Login · Signup (Adopter/Donor + channel picker) |
| **Admin** | `/admin` | Dashboard (stats, pending queue, charts) · Animals · Users · Adoptions · Donations · Events · Lookup tables · Communication · Reports |
| **Adopter** | `/adopter` | Browse pets (filters + detail modal) · Adoption wizard (`/adopter/adopt/:id`) · My requests (status timeline) |
| **Donor** | `/donor` | Donate (strategy-driven form) · My donations (history, receipts, tax statement) |
| **Volunteer** | `/volunteer` | My events (assignments + registrations) · Animals & care · Hours & certificate |
| Everyone (logged in) | `/profile`, `/notifications` | Profile + channel settings · Notification inbox grouped by channel |

The sidebar menu is generated per role; client routes are guarded by role
(`RequireRole` in `frontend/src/App.jsx`) **and** every API endpoint re-checks the
session server-side.

## Features

### Authentication
- Email + password login; session kept in an `HttpOnly` cookie (`SID`), 7-day expiry
- Public signup creates **Adopter** and **Donor** only; passwords hashed (SHA-256,
  constant-time comparison); duplicate emails rejected everywhere
- Notification-channel multi-select at signup and in profile settings

### Admin
- **Dashboard** — stat cards (animals, adopted, money donated, volunteer hours),
  pending-adoption queue with quick approve/reject, upcoming events, donations-by-type chart
- **Animals** — gallery with status/health badges, search, add/edit drawer, care-record
  panel (item + quantity per date), delete blocked while adoption requests exist
- **Users** — role tabs + search, add-user form driven by role factories (Volunteer
  skill/availability, Adopter home type, optional password), guarded deletes (donation
  records / adoption requests), volunteer hours + certificate generation
- **Adoptions** — list with expandable Decorator package details and cost, approve
  (Pending-only, animal must be Available) / reject / delete; the animal flips to
  *Adopted* automatically
- **Donations** — full history with receipts; new-donation modal on behalf of any
  donor; the selected payment strategy renders its own fields; yearly tax statements
- **Events** — create with category/skill/capacity; register users (ticket
  `EVT{id}-U{userId}`); assign volunteers with skill-matched recommendations; mark
  attendance; send reminders; cancel with notifications to all registered users
- **Lookup tables** — add/edit/delete values for Species, Volunteer skills, Event
  categories, Donation types, Care and resource types (duplicate-safe)
- **Communication** — direct message (any channel), broadcast to a whole role (each
  user on their preferred channels), broadcast to a channel's subscribers, custom
  social post, and one-click posting of every available animal (`#AdoptDontShop`)
- **Reports** — animals by status (pie), donations by type (bar), care quantities
  (bar), attendance rate, adoption fees collected, volunteer totals

### Adopter
- Browse + filter available pets, detail modal
- Adoption wizard: pick add-ons → live package description + total (Decorator)
- My requests with status timeline (Pending → Approved/Rejected) and package summary
- Profile editing with channel selection; per-channel notification inbox

### Donor
- Donate money (payment-strategy form) or in-kind items (estimated value)
- Automatic receipt; full donation history; yearly tax statement with money vs
  in-kind totals

### Volunteer
- Assigned events and tasks; register for open events (gets a ticket)
- Record care/resources for any animal (admin can too)
- Log hours; generate the volunteer certificate (requires > 0 logged hours)

## REST API Reference

Base URL: `http://localhost:8080/api` — all bodies and responses are JSON.
Authentication: the `SID` cookie set by login. Errors always look like
`{"error": "message"}`.

**Status codes:** `400` invalid input · `401` not logged in / bad credentials ·
`403` wrong role · `404` not found · `409` conflicts with current data (e.g. "already
registered", "value already exists") · `500` unexpected server error.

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
| `POST /animals` | admin | Add (`species` must exist in the lookup, age 0–40) |
| `PUT /animals/{id}` | admin | Update (only provided fields change) |
| `DELETE /animals/{id}` | admin | Delete (blocked if adoption requests exist) |
| `POST /animals/{id}/care` | admin, volunteer | Record care `{item, quantity}` (1–1000) |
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
| `POST /donations` | admin (any donor), donor (self) | Money: `{type:"Money", amount, paymentMethod, details[]}` · in-kind: `{type, amount}` — receipt + Observer notifications included in the response |
| `PUT /donations/{id}` | admin | Update amount/type (adjusts donor total) |
| `DELETE /donations/{id}` | admin | Delete (reverses donor total) |
| `GET /donations/{id}/receipt` | admin, owner | Receipt text |
| `GET /donors/{id}/history` | admin, self | Donor history + total |
| `GET /donors/{id}/tax-statement` | admin, self | Current-year statement with totals |

### Events
| Method & path | Access | Purpose |
|---|---|---|
| `GET /events` · `GET /events/{id}` | logged in | List / detail (with registered & attended IDs, assignments) |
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

### Reports & Communication
| Method & path | Access | Purpose |
|---|---|---|
| `GET /reports` | admin | All six impact reports as structured data |
| `POST /communication/users/{userId}` | admin | `{channel, message}` direct message |
| `POST /communication/roles` | admin | `{role, message}` broadcast (each user's preferred channels) |
| `POST /communication/channels` | admin | `{channel, message}` broadcast to subscribers |
| `POST /communication/posts` | admin | `{message}` custom social post + notify subscribers |
| `POST /communication/available-animals` | admin | One public post per available animal |

## Getting Started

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

Two terminals:

```bash
java -cp out shelter.Main        # terminal 1 — API on :8080
cd frontend && npm run dev       # terminal 2 — Vite dev server on :5173
```

Open http://localhost:5173 — `/api` requests are proxied to the Java server, so the
session cookie and CORS are handled for you.

## Demo Accounts

Seeded by `SampleData` only on the very first run (when `data/` does not exist yet).
Afterwards everything loads from `data/users.json`.

Password for **all** demo accounts: **`demo1234`**

| Role | Name | Email |
|------|------|-------|
| Admin | Ahmed | `ahmed@shelter.org` |
| Donor | Seif | `seif@mail.com` |
| Volunteer | Moaz | `moaz@mail.com` |
| Adopter | Patrick | `patrick@mail.com` |

## Data Files

All files live in `data/` and are rewritten atomically after every successful
operation.

| File | Contents |
|---|---|
| `users.json` | Accounts: id, role, contact info, `passwordHash`, preferred channels, per-channel notification histories, role extras (`totalDonated` / `skill`+`availability`+`hoursWorked` / `homeType`) |
| `animals.json` | Animals with species, breed, age, health, shelter status, needs and full care records |
| `donations.json` | Donations referencing donors by `donorId`, with amount, type, masked payment reference and date |
| `events.json` | Events with capacity, required skill, registered/attended user IDs and volunteer assignments |
| `adoptions.json` | Requests referencing adopter/animal by ID plus the **add-on names** (the Decorator chain is rebuilt from these on load) |
| `lookups.json` | The five reference tables (Species, Volunteer skills, Event categories, Donation types, Care and resource types) |

**Backup / reset:**

```bash
mv data data-backup      # back up; next start re-seeds fresh sample data
rm -rf data && mv data-backup data   # restore later (server stopped)
```

## Security

- Passwords stored only as SHA-256 hashes; comparison uses constant-time
  `MessageDigest.isEqual`; the plaintext `char[]` is wiped after use
- API responses never include the password hash (`ModelMaps.userToPublicMap`)
- Sessions: 24 random bytes, stored server-side, sent as an `HttpOnly`,
  `SameSite=Lax` cookie — not readable from JavaScript
- Authorization is enforced **server-side on every endpoint** (role + ownership
  checks), independent of the UI's route guards
- Known limitation (documented on purpose): the hash is **unsalted** — upgrading to a
  salted KDF (bcrypt/PBKDF2) would invalidate existing stored hashes and is left as
  future work
- CORS is only opened for the Vite dev server (`localhost:5173`); production is
  same-origin

## Project Structure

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
    factory/user/             AbstractUserFactory + 4 role factories
    factory/strategy/         Payment + notification abstract factories + 7 factories
    factory/decorator/        AbstractPackageAddonFactory + 4 add-on factories
    strategy/                 PaymentStrategy + 4 payments, NotificationStrategy +
                              3 channels, NotificationService (context), SocialMediaNotification
    decorator/                AdoptionPackage, BasicAdoption, PackageDecorator + 4 decorators
    observer/                 Observer + Subject interfaces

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
docs/                        RUN_STEPS.md · implementation-plan.md · task document
```

## Team Workflow & Git

| Branch | Contents |
|---|---|
| `main` | The current **web application** |
| `swing-version` | Frozen archive of the original Java Swing desktop app |

- Work on feature branches and open pull requests into `main` (as the team already does)
- `frontend/node_modules/` and `frontend/dist/` are git-ignored — teammates run
  `npm install` + `npm run build` once locally
- The backend still compiles with plain `javac`; no Maven/Gradle is required

## Documentation

- [`docs/RUN_STEPS.md`](docs/RUN_STEPS.md) — quick-start run guide + troubleshooting table
- [`docs/implementation-plan.md`](docs/implementation-plan.md) — historical checklist
  of the Swing phase (superseded by this README)
- [`docs/Major Task SP 2026.docx`](docs/Major%20Task%20SP%202026.docx) — the course task description
