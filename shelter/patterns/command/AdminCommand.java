package shelter.patterns.command;

// COMMAND pattern: one admin action that can be executed and undone.
public interface AdminCommand {
    void execute();

    void undo();

    String describe();
}
