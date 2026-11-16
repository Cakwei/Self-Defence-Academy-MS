package com.cakwei.self.defence.academy.ms;

/**
 * One piece of martial arts equipment stored in Equipment.txt.
 * File format: ID,Name,Category,Quantity,Condition,LastUpdated
 */
public class Equipment implements FileRecord {

    private String equipmentId;
    private String name;
    private String category;
    private int quantity;
    private String condition;
    private String lastUpdated;

    public Equipment(String equipmentId, String name, String category,
                     int quantity, String condition, String lastUpdated) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.condition = condition;
        this.lastUpdated = lastUpdated;
    }

    /** Rebuilds an Equipment object from one line of the file. Returns null if the line is broken */
    public static Equipment fromFileString(String line) {
        String[] parts = line.split(java.util.regex.Pattern.quote(DELIMITER), -1);
        if (parts.length < 6) {
            return null;
        }
        try {
            return new Equipment(parts[0].trim(), parts[1].trim(), parts[2].trim(),
                    Integer.parseInt(parts[3].trim()), parts[4].trim(), parts[5].trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String getId() {
        return equipmentId;
    }

    @Override
    public String toFileString() {
        return String.join(DELIMITER, equipmentId, name, category,
                String.valueOf(quantity), condition, lastUpdated);
    }

    /** True if the keyword appears in the ID, name or category (case-insensitive) */
    public boolean matches(String keyword) {
        String k = keyword.toLowerCase().trim();
        return equipmentId.toLowerCase().contains(k)
                || name.toLowerCase().contains(k)
                || category.toLowerCase().contains(k);
    }

    public Object[] toTableRow() {
        return new Object[]{equipmentId, name, category, quantity, condition, lastUpdated};
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }

    @Override
    public String toString() {
        return equipmentId + " - " + name;
    }
}
