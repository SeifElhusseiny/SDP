package shelter.patterns.command;

import shelter.model.LookupTable;

// Deletes one value; undo inserts it back at the same position.
public class DeleteLookupValueCommand implements Command {
    private final LookupTable table;
    private final int index;
    private String removedValue;

    public DeleteLookupValueCommand(LookupTable table, int index) {
        this.table = table;
        this.index = index;
    }

    @Override
    public void execute() {
        if (index < 0 || index >= table.getAll().size()) {
            throw new IllegalArgumentException("Invalid value number for " + table.getName() + ".");
        }
        removedValue = table.getAll().get(index);
        table.delete(index);
    }

    @Override
    public void undo() {
        table.insert(index, removedValue);
    }

    @Override
    public String getLabel() {
        return "Delete \"" + removedValue + "\" from " + table.getName();
    }

    @Override
    public String getTarget() {
        return table.getName();
    }
}
