package com.cakwei.self.defence.academy.ms.managers;

import com.cakwei.self.defence.academy.ms.Equipment;
import com.cakwei.self.defence.academy.ms.FileRecord;
import com.cakwei.self.defence.academy.ms.utils.FileHandler;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Business logic for the equipment inventory (add, view, search, update, delete). */
public class EquipmentManager {

    public static final String FILE_PATH = "src/main/java/com/cakwei/self/defence/academy/ms/db/Equipment.txt";
    public static final String ID_PREFIX = "EQ";
    private String[] categories = {"Mats", "Bags", "Gloves", "Uniforms", "Protective Gear", "Other"};
    private String[] conditions = {"Good", "Fair", "Damaged", "Under Repair"};

    private final String filePath;
    private FileHandler<Equipment> fileHandler;

    public EquipmentManager() {
        this(FILE_PATH);
    }

    public EquipmentManager(String filePath) {
        this.filePath = filePath;
        this.fileHandler = new FileHandler<>(filePath, Equipment::fromFileString);
    }

    public List<Equipment> getAll() {
        return fileHandler.readAll();
    }

    public Equipment findById(String id) {
        for (Equipment e : getAll()) {
            if (e.getId().equalsIgnoreCase(id)) {
                return e;
            }
        }
        return null;
    }

    /** Returns everything if the keyword is blank, otherwise items whose ID, name or category match. */
    public List<Equipment> search(String keyword) {
        List<Equipment> all = getAll();
        if (keyword == null || keyword.trim().isEmpty()) {
            return all;
        }
        List<Equipment> result = new ArrayList<>();
        for (Equipment e : all) {
            if (e.matches(keyword)) {
                result.add(e);
            }
        }
        return result;
    }

    public String nextId() {
        return fileHandler.generateNextId(ID_PREFIX);
    }

    public Equipment add(String name, String category, int quantity, String condition) {
        List<Equipment> all = getAll();
        checkDuplicateName(all, name, null);
        Equipment equipment = new Equipment(nextId(), name.trim(), category.trim(),
                quantity, condition, LocalDate.now().toString());
        all.add(equipment);
        save(all);
        return equipment;
    }

    public void update(String id, String name, String category, int quantity, String condition) {
        List<Equipment> all = getAll();
        checkDuplicateName(all, name, id);
        for (Equipment e : all) {
            if (e.getId().equals(id)) {
                e.setName(name.trim());
                e.setCategory(category.trim());
                e.setQuantity(quantity);
                e.setCondition(condition);
                e.setLastUpdated(LocalDate.now().toString());
                save(all);
                return;
            }
        }
        throw new IllegalArgumentException("Equipment " + id + " was not found.");
    }

    public void delete(String id) {
        List<Equipment> all = getAll();
        boolean removed = all.removeIf(e -> e.getId().equals(id));
        if (!removed) {
            throw new IllegalArgumentException("Equipment " + id + " was not found.");
        }
        save(all);
    }

    /** Checks the form inputs. Returns an error message, or null if everything is valid. */
    public static String validate(String name, String category, String quantityText, String condition) {
        if (name == null || name.trim().isEmpty()) {
            return "Name cannot be empty.";
        }
        if (category == null || category.trim().isEmpty()) {
            return "Category cannot be empty.";
        }
        if (condition == null || condition.trim().isEmpty()) {
            return "Please choose a condition.";
        }
        if (name.contains(FileRecord.DELIMITER) || category.contains(FileRecord.DELIMITER)) {
            return "Fields cannot contain the '|' character.";
        }
        try {
            int quantity = Integer.parseInt(quantityText.trim());
            if (quantity < 0) {
                return "Quantity cannot be negative.";
            }
        } catch (NumberFormatException e) {
            return "Quantity must be a whole number.";
        }
        return null;
    }

    private void checkDuplicateName(List<Equipment> all, String name, String ignoreId) {
        for (Equipment e : all) {
            if (e.getName().equalsIgnoreCase(name.trim()) && !e.getId().equals(ignoreId)) {
                throw new IllegalArgumentException("\"" + name.trim() + "\" already exists as "
                        + e.getId() + ". Update that record instead.");
            }
        }
    }

    private void save(List<Equipment> all) {
        if (!fileHandler.writeAll(all)) {
            throw new IllegalStateException("Could not save to " + filePath);
        }
    }

    public String[] getCategories() {
        return categories;
    }

    public String[] getConditions() {
        return conditions;
    }
}
