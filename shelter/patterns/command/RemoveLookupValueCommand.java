package shelter.patterns.command;

import java.util.List;
import java.util.Objects;

import shelter.model.LookupTable;

public class RemoveLookupValueCommand implements AdminCommand {
    private final LookupTable table;
    private final int index;
    private String removedValue;

    public RemoveLookupValueCommand(LookupTable table, int index) {
        this.table = Objects.requireNonNull(table, "Lookup table cannot be null.");
        this.index = index;
    }

    @Override
    public void execute() {
        if (removedValue != null) {
            throw new IllegalStateException("This command has already been executed.");
        }
        List<String> values = table.getAll();
        if (index < 0 || index >= values.size()) {
            throw new IllegalArgumentException("No value at position " + index + " in " + table.getName() + ".");
        }
        String previous = values.get(index);
        table.delete(index);
        removedValue = previous;
    }

    @Override
    public void undo() {
        if (removedValue == null) {
            throw new IllegalStateException("This command has not been executed.");
        }
        if (!table.insert(index, removedValue)) {
            throw new IllegalStateException("Could not restore \"" + removedValue + "\" into " + table.getName() + ".");
        }
        removedValue = null;
    }

    @Override
    public String describe() {
        return "Remove position " + index + " from " + table.getName();
    }
}
