package shelter.patterns.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public class AdminInvoker {
    private final Deque<AdminCommand> history = new ArrayDeque<>();

    public void run(AdminCommand command) {
        Objects.requireNonNull(command, "Command cannot be null.");
        command.execute();
        history.push(command);
    }

    public void undo() {
        if (history.isEmpty()) {
            throw new IllegalStateException("There is nothing to undo.");
        }
        history.peek().undo();
        history.pop();
    }

    // Newest command first.
    public List<AdminCommand> getHistory() {
        return new ArrayList<>(history);
    }
}
