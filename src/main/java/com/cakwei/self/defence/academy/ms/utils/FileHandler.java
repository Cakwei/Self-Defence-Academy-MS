package com.cakwei.self.defence.academy.ms.utils;

import com.cakwei.self.defence.academy.ms.FileRecord;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Generic text-file storage for any FileRecord type.
 *
 * @param <T> the record type stored in the file
 */
public class FileHandler<T extends FileRecord> {

    private File file;
    private Function<String, T> parser;

    public FileHandler(String filePath, Function<String, T> parser) {
        this.file = new File(filePath);
        this.parser = parser;
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            System.err.println("Could not create file: " + file.getPath());
        }
    }

    /** Reads every valid line in the file. Broken lines are skipped. */
    public List<T> readAll() {
        List<T> records = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                T record = parser.apply(line);
                if (record != null) {
                    records.add(record);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read file: " + file.getPath());
        }
        return records;
    }

    /** Overwrites the file with the given records. Returns false if saving failed. */
    public boolean writeAll(List<T> records) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file, false))) {
            for (T record : records) {
                writer.println(record.toFileString());
            }
            return true;
        } catch (IOException e) {
            System.err.println("Could not write file: " + file.getPath());
            return false;
        }
    }

    /** Finds the highest existing number for the prefix and returns the next ID, e.g. EQ007. */
    public String generateNextId(String prefix) {
        int max = 0;
        for (T record : readAll()) {
            String id = record.getId();
            if (id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                    // ID doesn't follow the pattern; skip it
                }
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }
}
