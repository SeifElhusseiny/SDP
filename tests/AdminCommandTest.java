import java.util.List;

import shelter.model.LookupTable;
import shelter.patterns.command.AddLookupValueCommand;
import shelter.patterns.command.AdminCommand;
import shelter.patterns.command.AdminInvoker;
import shelter.patterns.command.RemoveLookupValueCommand;
import shelter.patterns.command.RenameLookupValueCommand;

public class AdminCommandTest {
    public static void main(String[] args) {
        LookupTable table = new LookupTable("Test", "A", "B", "C");
        AdminInvoker invoker = new AdminInvoker();

        invoker.run(new AddLookupValueCommand(table, "D"));
        assertValues(table, "A", "B", "C", "D");
        invoker.undo();
        assertValues(table, "A", "B", "C");

        invoker.run(new RenameLookupValueCommand(table, 1, "Bee"));
        assertValues(table, "A", "Bee", "C");
        invoker.undo();
        assertValues(table, "A", "B", "C");

        invoker.run(new RemoveLookupValueCommand(table, 1));
        assertValues(table, "A", "C");
        invoker.undo();
        assertValues(table, "A", "B", "C");

        invoker.run(new AddLookupValueCommand(table, "D"));
        invoker.run(new RenameLookupValueCommand(table, 0, "Alpha"));
        invoker.run(new RemoveLookupValueCommand(table, 2));
        assertValues(table, "Alpha", "B", "D");
        List<AdminCommand> history = invoker.getHistory();
        if (history.size() != 3 || !history.get(0).describe().startsWith("Remove")) {
            throw new AssertionError("History must list the newest command first.");
        }
        invoker.undo();
        invoker.undo();
        invoker.undo();
        assertValues(table, "A", "B", "C");
        if (!invoker.getHistory().isEmpty()) {
            throw new AssertionError("History should be empty.");
        }

        expectFailure(() -> invoker.run(new AddLookupValueCommand(table, "A")), IllegalArgumentException.class);
        expectFailure(() -> invoker.run(new RenameLookupValueCommand(table, 9, "X")), IllegalArgumentException.class);
        expectFailure(() -> invoker.run(new RenameLookupValueCommand(table, 0, "")), IllegalArgumentException.class);
        expectFailure(() -> invoker.run(new RemoveLookupValueCommand(table, -1)), IllegalArgumentException.class);
        expectFailure(invoker::undo, IllegalStateException.class);
        assertValues(table, "A", "B", "C");
        if (!invoker.getHistory().isEmpty()) {
            throw new AssertionError("Failed commands must not enter history.");
        }

        AdminCommand command = new AddLookupValueCommand(table, "D");
        expectFailure(command::undo, IllegalStateException.class);
        command.execute();
        expectFailure(command::execute, IllegalStateException.class);
        command.undo();
        assertValues(table, "A", "B", "C");

        if (table.insert(4, "X") || table.insert(-1, "X") || table.insert(1, "A") || table.insert(1, "")) {
            throw new AssertionError("Invalid inserts must be rejected.");
        }
        assertValues(table, "A", "B", "C");
        System.out.println("Admin command pattern passed.");
    }

    private static void assertValues(LookupTable table, String... expected) {
        if (!table.getAll().equals(List.of(expected))) {
            throw new AssertionError("Expected " + List.of(expected) + " but got " + table.getAll());
        }
    }

    private static void expectFailure(Runnable action, Class<? extends RuntimeException> type) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (type.isInstance(exception)) {
                return;
            }
            throw exception;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
