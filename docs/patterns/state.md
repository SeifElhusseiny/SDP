# State pattern: adoption requests

**Owner:** Kirollous · **Package:** `shelter/patterns/state/`

## The problem

An adoption request goes through stages: it starts *Pending*, the admin approves or rejects it, and an approved request is later *Completed* when the animal goes home. What `approve`, `reject` and `complete` are allowed to do depends on the stage. Without the pattern, every action would need an `if (status.equals("Pending")) … else if …` check, repeated in several places.

## How the pattern solves it

As in the lecture's gumball machine, each stage is a class, and the request (the Context) hands every action to its current state object. The states move the request to the next state themselves with `request.setState(...)`. So there is no `if` or `switch` on the status text.

| Role | Class |
|---|---|
| «Context» | `model/AdoptionRequest` holds the current `AdoptionState` and delegates `approve()`, `reject()` and `complete()` to it |
| «State» | `AdoptionState`: `getName()`, `approve(r)`, `reject(r)`, `complete(r)` |
| «ConcreteState» | `PendingState`, `ApprovedState`, `RejectedState`, `CompletedState` |

## State diagram

```
                 approve()                complete()
   ┌─────────┐ ───────────► ┌──────────┐ ───────────► ┌───────────┐
●─►│ Pending │              │ Approved │              │ Completed │
   └─────────┘              └──────────┘              └───────────┘
        │ reject()
        ▼
   ┌──────────┐
   │ Rejected │
   └──────────┘
```

| Current state | approve() | reject() | complete() |
|---|---|---|---|
| Pending | → Approved (animal becomes "Adopted") | → Rejected | refused |
| Approved | refused | refused | → Completed |
| Rejected | refused | refused | refused |
| Completed | refused | refused | refused |

A refused action throws `IllegalStateException("This request is already <state>.")`, which the API returns as a clear error.

## One pattern per job

- The states only change the request's state (and the animal's status on approval). They **never send notifications** and do not know `NotificationService`.
- `AdoptionService` is a plain client: it calls `request.approve()` (or `reject()` / `complete()`), saves, and then sends the adopter a message through `NotificationService.sendOnPreferredChannels(...)` (Strategy).
- Saved JSON keeps the same `"status"` text. On loading, `AdoptionRequest.setStatus(text)` looks the text up in a map of the four states, so the request comes back in the right state after a restart.

## API

- `POST /api/adoptions/{id}/approve` (Admin)
- `POST /api/adoptions/{id}/reject` (Admin)
- `POST /api/adoptions/{id}/complete` (Admin)
