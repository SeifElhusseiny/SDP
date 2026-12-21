# Iterator pattern

**Purpose:** go through the shelter's animals one by one without knowing how they are stored.

| Role | Class |
|---|---|
| Iterator | `AnimalIterator` |
| ConcreteIterator | `AllAnimalsIterator`, `AvailableAnimalsIterator` |
| Aggregate | `AnimalAggregate` |
| ConcreteAggregate | `AnimalCollection` |

**How it works:** the client asks `AnimalCollection` for an iterator, then calls `hasNext()` and `next()`.
The array stays private inside the pattern, so the client never touches it.

**Why two iterators:** the client's loop stays the same whether it wants all animals or only available ones.
The filtering rule lives in `AvailableAnimalsIterator`.

**Why it helps:** if the collection later stores animals differently, the client code does not change.