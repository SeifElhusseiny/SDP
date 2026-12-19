package shelter.patterns.command;

// COMMAND pattern: every edit is wrapped in an object that knows how to
// do itself and how to undo itself. The CommandHistory (the invoker) keeps
// those objects so the admin can undo and redo edits.
public interface Command {

    // Performs the edit. Throws if the edit is not allowed.
    void execute();

    // Reverses exactly what execute() did.
    void undo();

    // Short text for the Undo/Redo buttons, e.g. "Add \"Hamster\" to Species".
    String getLabel();

    // The lookup table this command changed (so the UI can refresh it).
    String getTarget();
}
