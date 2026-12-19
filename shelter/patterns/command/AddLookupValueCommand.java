package shelter.patterns.command;

import shelter.model.LookupTable;

// Adds a value to the end of a lookup table; undo removes it again.
public class AddLookupValueCommand implements Command {
    private final LookupTable table;
    private final String value;
    private int addedAt = -1;

    public AddLookupValueCommand(LookupTable table, String value) {
        this.table = table;
        this.value = value;
    }

    @Override
    public void execute() {
        if (!table.add(value)) {
            throw new IllegalStateException("That value already exists.");
        }
        addedAt = table.getAll().size() - 1;
    }

    @Override
    public void undo() {
        table.delete(addedAt);
    }

    @Override
    public String getLabel() {
        return "Add \"" + value + "\" to " + table.getName();
    }

    @Override
    public String getTarget() {
        return table.getName();
    }
}
