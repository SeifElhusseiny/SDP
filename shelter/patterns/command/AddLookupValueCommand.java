package shelter.patterns.command;

import java.util.Objects;

import shelter.model.LookupTable;

public class AddLookupValueCommand implements AdminCommand {
    private final LookupTable table;
    private final String value;
    private int addedIndex = -1;

    public AddLookupValueCommand(LookupTable table, String value) {
        this.table = Objects.requireNonNull(table, "Lookup table cannot be null.");
        this.value = Objects.requireNonNull(value, "Value cannot be null.");
    }

    @Override
    public void execute() {
        if (addedIndex >= 0) {
            throw new IllegalStateException("This command has already been executed.");
        }
        if (!table.add(value)) {
            throw new IllegalArgumentException("Value must be non-empty and not already in " + table.getName() + ".");
        }
        addedIndex = table.getAll().size() - 1;
    }

    @Override
    public void undo() {
        if (addedIndex < 0) {
            throw new IllegalStateException("This command has not been executed.");
        }
        table.delete(addedIndex);
        addedIndex = -1;
    }

    @Override
    public String describe() {
        return "Add \"" + value + "\" to " + table.getName();
    }
}
