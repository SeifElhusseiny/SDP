package shelter.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.model.LookupTable;
import shelter.model.ShelterModel;
import shelter.patterns.command.AddLookupValueCommand;
import shelter.patterns.command.Command;
import shelter.patterns.command.CommandHistory;
import shelter.patterns.command.DeleteLookupValueCommand;
import shelter.patterns.command.UpdateLookupValueCommand;

// CRUD for the lookup tables (species, skills, event categories, ...).
// COMMAND pattern: every add/rename/delete is a Command object run through
// a CommandHistory, which is what makes Undo and Redo possible.
public class LookupService {
    private final ShelterModel model;
    private final JsonDatabase database;
    private final CommandHistory history = new CommandHistory();

    public LookupService(ShelterModel model, JsonDatabase database) {
        this.model = model;
        this.database = database;
    }

    public Map<String, Object> listAll() {
        Map<String, Object> result = new LinkedHashMap<>();
        for (LookupTable table : model.getAllLookupTables()) {
            result.put(table.getName(), table.getAll());
        }
        return result;
    }

    public List<String> listValues(String tableName) {
        return findTable(tableName).getAll();
    }

    public List<String> addValue(String tableName, Map<String, Object> body) {
        LookupTable table = findTable(tableName);
        String value = ServiceUtil.requireText(body, "value", "Value");
        history.run(new AddLookupValueCommand(table, value));
        database.save(model);
        return table.getAll();
    }

    // Index is 0-based (the frontend numbering is 1-based).
    public List<String> updateValue(String tableName, int index, Map<String, Object> body) {
        LookupTable table = findTable(tableName);
        String value = ServiceUtil.requireText(body, "value", "Value");
        history.run(new UpdateLookupValueCommand(table, index, value));
        database.save(model);
        return table.getAll();
    }

    public List<String> deleteValue(String tableName, int index) {
        LookupTable table = findTable(tableName);
        history.run(new DeleteLookupValueCommand(table, index));
        database.save(model);
        return table.getAll();
    }

    // ---------- Undo / Redo (COMMAND pattern) ----------

    public Map<String, Object> historyState() {
        return history.describe();
    }

    public Map<String, Object> undo() {
        Command command = history.undo();
        database.save(model);
        return afterHistoryChange(command, "Undid: ");
    }

    public Map<String, Object> redo() {
        Command command = history.redo();
        database.save(model);
        return afterHistoryChange(command, "Redid: ");
    }

    // Tells the frontend which table changed, its new values and the new button state.
    private Map<String, Object> afterHistoryChange(Command command, String prefix) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("table", command.getTarget());
        result.put("values", findTable(command.getTarget()).getAll());
        result.put("message", prefix + command.getLabel());
        result.put("history", history.describe());
        return result;
    }

    public List<String> tableNames() {
        List<String> names = new ArrayList<>();
        for (LookupTable table : model.getAllLookupTables()) {
            names.add(table.getName());
        }
        return names;
    }

    private LookupTable findTable(String tableName) {
        for (LookupTable table : model.getAllLookupTables()) {
            if (table.getName().equalsIgnoreCase(tableName)) {
                return table;
            }
        }
        throw new IllegalArgumentException("Unknown lookup table: " + tableName);
    }
}
