package shelter.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.model.LookupTable;
import shelter.model.ShelterModel;
import shelter.patterns.command.AddLookupValueCommand;
import shelter.patterns.command.AdminCommand;
import shelter.patterns.command.AdminInvoker;
import shelter.patterns.command.RemoveLookupValueCommand;
import shelter.patterns.command.RenameLookupValueCommand;

// CRUD for the lookup tables (species, skills, event categories, ...).
// Every change runs as a Command through one invoker so it can be undone.
public class LookupService {
    private final ShelterModel model;
    private final JsonDatabase database;
    private final AdminInvoker invoker = new AdminInvoker();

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

    public synchronized List<String> addValue(String tableName, Map<String, Object> body) {
        LookupTable table = findTable(tableName);
        String value = ServiceUtil.requireText(body, "value", "Value");
        if (table.getAll().contains(value)) {
            throw new IllegalStateException("That value already exists.");
        }
        invoker.run(new AddLookupValueCommand(table, value));
        database.save(model);
        return table.getAll();
    }

    // Index is 0-based (the frontend numbering is 1-based).
    public synchronized List<String> updateValue(String tableName, int index, Map<String, Object> body) {
        LookupTable table = findTable(tableName);
        String value = ServiceUtil.requireText(body, "value", "Value");
        List<String> current = table.getAll();
        for (int i = 0; i < current.size(); i++) {
            if (i != index && current.get(i).equals(value)) {
                throw new IllegalStateException("That value already exists.");
            }
        }
        invoker.run(new RenameLookupValueCommand(table, index, value));
        database.save(model);
        return table.getAll();
    }

    public synchronized List<String> deleteValue(String tableName, int index) {
        LookupTable table = findTable(tableName);
        invoker.run(new RemoveLookupValueCommand(table, index));
        database.save(model);
        return table.getAll();
    }

    // Undoes the newest lookup change and saves the restored tables.
    public synchronized Map<String, Object> undo() {
        if (invoker.getHistory().isEmpty()) {
            throw new IllegalStateException("Nothing to undo.");
        }
        String undone = invoker.getHistory().get(0).describe();
        invoker.undo();
        database.save(model);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("undone", undone);
        result.put("lookups", listAll());
        return result;
    }

    // Newest change first.
    public synchronized List<String> history() {
        List<String> descriptions = new ArrayList<>();
        for (AdminCommand command : invoker.getHistory()) {
            descriptions.add(command.describe());
        }
        return descriptions;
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
