package shelter.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.model.LookupTable;
import shelter.model.ShelterModel;

// CRUD for the lookup tables (species, skills, event categories, ...).
public class LookupService {
    private final ShelterModel model;
    private final JsonDatabase database;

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
        if (!table.add(value)) {
            throw new IllegalStateException("That value already exists.");
        }
        database.save(model);
        return table.getAll();
    }

    // Index is 0-based (the frontend numbering is 1-based).
    public List<String> updateValue(String tableName, int index, Map<String, Object> body) {
        LookupTable table = findTable(tableName);
        String value = ServiceUtil.requireText(body, "value", "Value");
        if (!table.update(index, value)) {
            throw new IllegalArgumentException("Invalid value number for " + table.getName() + ".");
        }
        database.save(model);
        return table.getAll();
    }

    public List<String> deleteValue(String tableName, int index) {
        LookupTable table = findTable(tableName);
        if (!table.delete(index)) {
            throw new IllegalArgumentException("Invalid value number for " + table.getName() + ".");
        }
        database.save(model);
        return table.getAll();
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
