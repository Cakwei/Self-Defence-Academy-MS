package com.cakwei.self.defence.academy.ms;

/**
 * Anything that can be saved as one line in a text file.
 * Equipment and FacilityIssue both implement this, so one generic
 * FileHandler can load, save and generate IDs for either type.
 */
public interface FileRecord {

    String DELIMITER = "|";

    String getId();

    String toFileString();
}
