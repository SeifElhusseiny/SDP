package shelter.patterns.command;

import java.util.List;
import java.util.Objects;

import shelter.model.LookupTable;

public class RenameLookupValueCommand implements AdminCommand {
    private final LookupTable table;
    private final int index;
    private final String newValue;
    private String oldValue;

    public RenameLookupValueCommand(LookupTable table, int index, String newValue) {
        this.table = Objects.requireNonNull(table, "Lookup table cannot be null.");
        this.index = index;
        this.newValue = Objects.requireNonNull(newValue, "Value cannot be null.");
    }

    @Override
    public void execute() {
        if (oldValue != null) {
            throw new IllegalStateException("This command has already been executed.");
        }
        List<String> values = table.getAll();
        if (index < 0 || index >= values.size()) {
            throw new IllegalArgumentException("No value at position " + index + " in " + table.getName() + ".");
        }
        String previous = values.get(index);
        if (newValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Value cannot be empty.");
        }
        if (!table.update(index, newValue)) {
            throw new IllegalArgumentException("Value already exists in " + table.getName() + ".");
        }
        oldValue = previous;
    }

    @Override
    public void undo() {
        if (oldValue == null) {
            throw new IllegalStateException("This command has not been executed.");
        }
        table.update(index, oldValue);
        oldValue = null;
    }

    @Override
    public String describe() {
        return "Rename position " + index + " in " + table.getName() + " to \"" + newValue + "\"";
    }
}
