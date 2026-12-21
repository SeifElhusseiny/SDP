# State pattern

**Purpose:** an adoption request behaves differently depending on where it is in its life:
pending, approved, rejected or completed.

| Role | Class |
|---|---|
| Context | `AdoptionRequest` |
| State | `AdoptionState` |
| ConcreteState | `PendingState`, `ApprovedState`, `RejectedState`, `CompletedState` |

**How it works:** `AdoptionRequest` keeps one `AdoptionState` object and passes `approve()`, `reject()`
and `complete()` to it. Each state decides whether the action is allowed. If it is, the state itself calls
`request.setState(...)` with the next state; if not, it throws
`IllegalStateException("This request is already <name>.")`.

**State diagram:**

```mermaid
stateDiagram-v2
    [*] --> Pending
    Pending --> Approved : approve() / animal becomes "Adopted"
    Pending --> Rejected : reject()
    Approved --> Completed : complete()
    Rejected --> [*]
    Completed --> [*]
```

| Action | Pending | Approved | Rejected | Completed |
|---|---|---|---|---|
| `approve()` | → Approved | refused | refused | refused |
| `reject()` | → Rejected | refused | refused | refused |
| `complete()` | refused | → Completed | refused | refused |

**Saving and loading:** the JSON file still stores the status as text. `getStatus()` returns
`state.getName()`, and when a saved request is loaded, `setStatus(text)` uses `AdoptionStates.fromName(text)`
to get the matching state back.

**What the states do not do:** they never send notifications. `AdoptionService` calls the transition and,
only when it succeeds, sends the adopter a message through `NotificationService` (Strategy).

**Why it helps:** there are no `if (status.equals("Pending"))` checks in the service or the model.
Adding a new step (for example "Cancelled") means adding one state class, not editing every method.
