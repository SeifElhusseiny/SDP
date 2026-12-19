package shelter.patterns.command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

// COMMAND pattern - the invoker. Runs commands and remembers them on an
// undo stack. Undoing moves a command to the redo stack; running a brand
// new command clears the redo stack (the usual editor behaviour).
public class CommandHistory {
    private static final int MAX_HISTORY = 50;

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public synchronized void run(Command command) {
        command.execute();
        undoStack.push(command);
        if (undoStack.size() > MAX_HISTORY) {
            undoStack.removeLast();
        }
        redoStack.clear();
    }

    public synchronized Command undo() {
        if (undoStack.isEmpty()) {
            throw new IllegalStateException("Nothing to undo.");
        }
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return command;
    }

    public synchronized Command redo() {
        if (redoStack.isEmpty()) {
            throw new IllegalStateException("Nothing to redo.");
        }
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        return command;
    }

    public synchronized boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public synchronized boolean canRedo() {
        return !redoStack.isEmpty();
    }

    // Small summary the frontend uses to enable and label its buttons.
    public synchronized Map<String, Object> describe() {
        Map<String, Object> state = new LinkedHashMap<>();
        state.put("canUndo", canUndo());
        state.put("canRedo", canRedo());
        state.put("undoLabel", undoStack.isEmpty() ? null : undoStack.peek().getLabel());
        state.put("redoLabel", redoStack.isEmpty() ? null : redoStack.peek().getLabel());
        return state;
    }
}
