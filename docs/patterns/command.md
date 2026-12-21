# Command pattern

Admin changes to a lookup table are objects that can be run and undone.

| Role | Class |
|---|---|
| Command | `AdminCommand` |
| ConcreteCommand | `AddLookupValueCommand`, `RenameLookupValueCommand`, `RemoveLookupValueCommand` |
| Receiver | `LookupTable` |
| Invoker | `AdminInvoker` |

`AdminInvoker.run(command)` executes a command and pushes it on a history stack.
`undo()` calls `undo()` on the newest command and then removes it from the stack.
`getHistory()` returns a copy, newest command first. The invoker only uses
`AdminCommand`, never a concrete command.

Each command stores what it needs to restore the table:
- Add remembers the position of the added value and removes it on undo.
- Rename remembers the old value and restores it at the same position.
- Remove remembers the removed value and index and restores it with `LookupTable.insert(index, value)`.

A command whose `execute()` fails throws an exception, is not added to history,
and does not change the table. A command cannot be executed twice, or undone before it runs.

## Client: lookup tables

`LookupService` keeps one `AdminInvoker`. Add, update and delete build the matching
command and run it through the invoker, then save. Admin-only routes:
- `POST /api/lookups/undo` undoes the newest change, saves, and returns the tables.
  With an empty history it answers 409 `Nothing to undo.`
- `GET /api/lookups/history` lists the changes, newest first.

History is kept in memory, so it starts empty after a server restart.
Test (run from an empty folder, it writes `data\`): `java -cp out LookupUndoTest`.

To run the focused test after compiling the backend into `out`:

```powershell
javac -cp out -d out tests\AdminCommandTest.java
java -cp out AdminCommandTest
```
