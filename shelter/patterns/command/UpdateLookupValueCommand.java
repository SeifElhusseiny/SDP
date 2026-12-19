package shelter.patterns.command;

import shelter.model.LookupTable;

// Renames one value; undo puts the old text back.
public class UpdateLookupValueCommand implements Command {
    private final LookupTable table;
    private final int index;
    private final String newValue;
    private String oldValue;

    public UpdateLookupValueCommand(LookupTable table, int index, String newValue) {
        this.table = table;
        this.index = index;
        this.newValue = newValue;
    }

    @Override
    public void execute() {
        if (index < 0 || index >= table.getAll().size()) {
            throw new IllegalArgumentException("Invalid value number for " + table.getName() + ".");
        }
        oldValue = table.getAll().get(index);
        if (!table.update(index, newValue)) {
            throw new IllegalArgumentException("Invalid value number for " + table.getName() + ".");
        }
    }

    @Override
    public void undo() {
        table.update(index, oldValue);
    }

    @Override
    public String getLabel() {
        return "Rename \"" + oldValue + "\" to \"" + newValue + "\" in " + table.getName();
    }

    @Override
    public String getTarget() {
        return table.getName();
    }
}
