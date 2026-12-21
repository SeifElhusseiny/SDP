# Protection Proxy Pattern (`shelter.patterns.proxy`)

## Problem
Different shelter roles need different levels of write access to animal records:
- **Admin** may update every field of an animal (`name`, `species`, `breed`, `age`, `healthStatus`, `needs`, `status`, `icon`).
- **Volunteer** may update only care-related fields (`healthStatus` and `needs`).
- **Adopter** and **Donor** have read-only access and must be rejected if they attempt any modification.

Putting role checks inside `AnimalRoutes` or scattering `if ("Admin".equals(...))` checks throughout `AnimalService` mixes access control with HTTP routing and business logic, and prevents partial role-based field updates cleanly.

## Solution (Protection Proxy)
We define a single `Subject` interface (`AnimalRecord`) implemented by both the real domain entity (`Animal`) and the access-controlling proxy (`ProtectiveAnimalProxy`):

| Role | Class | Responsibility |
|---|---|---|
| `«Subject»` | `shelter.patterns.proxy.AnimalRecord` | Declares `getInfo()` and all `updateX(...)` operations on an animal record. |
| `«RealSubject»` | `shelter.model.Animal` | Implements `AnimalRecord`; each `updateX(...)` delegates directly to its setter. |
| `«Proxy»` | `shelter.patterns.proxy.ProtectiveAnimalProxy` | Wraps an `Animal` and the `User` making the request; checks role permissions and throws `SecurityException` on unauthorized edits before forwarding allowed calls to `Animal`. |
| Client | `shelter.service.AnimalService` | Wraps the target `Animal` in `new ProtectiveAnimalProxy(animal, currentUser)` and interacts only through `AnimalRecord`. |

## Access Rules
| Role | `getInfo()` | `updateHealthStatus`, `updateNeeds` | `updateName`, `updateSpecies`, `updateBreed`, `updateAge`, `updateStatus`, `updateIcon` |
|---|---|---|---|
| **Admin** | Allowed | Allowed | Allowed |
| **Volunteer** | Allowed | Allowed | Denied (`SecurityException` → HTTP `403`) |
| **Adopter / Donor / unauthenticated** | Allowed | Denied (`SecurityException` → HTTP `403`) | Denied (`SecurityException` → HTTP `403`) |

## Request Flow
1. `PUT /api/animals/{id}` in `AnimalRoutes` authenticates the caller with `ctx.user()` (no role check in the route) and passes `user` to `AnimalService.update(id, body, user)`.
2. `AnimalService.update` creates `AnimalRecord record = new ProtectiveAnimalProxy(animal, currentUser)` and calls only `AnimalRecord` methods for fields present in the request body.
3. If the caller lacks permission for any requested field, `ProtectiveAnimalProxy` throws `SecurityException` before saving, and `AnimalRoutes` translates it to `ApiError.forbidden(...)` (HTTP `403`).
