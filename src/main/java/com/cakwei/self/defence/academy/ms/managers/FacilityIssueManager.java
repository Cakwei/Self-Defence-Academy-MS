package com.cakwei.self.defence.academy.ms.managers;

import com.cakwei.self.defence.academy.ms.FacilityIssue;
import com.cakwei.self.defence.academy.ms.FileRecord;
import com.cakwei.self.defence.academy.ms.utils.FileHandler;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Business logic for facility problems (view, search and update). */
public class FacilityIssueManager {

    public static final String FILE_PATH = "src/main/java/com/cakwei/self/defence/academy/ms/db/FacilityIssues.txt";
    public static final String ID_PREFIX = "FI";
    public static final String ALL_STATUSES = "All";

    private final String filePath;
    private FileHandler<FacilityIssue> fileHandler;

    public FacilityIssueManager() {
        this(FILE_PATH);
    }

    public FacilityIssueManager(String filePath) {
        this.filePath = filePath;
        this.fileHandler = new FileHandler<>(filePath, FacilityIssue::fromFileString);
    }

    public List<FacilityIssue> getAll() {
        return fileHandler.readAll();
    }

    public FacilityIssue findById(String id) {
        for (FacilityIssue issue : getAll()) {
            if (issue.getId().equalsIgnoreCase(id)) {
                return issue;
            }
        }
        return null;
    }

    /** Filters by keyword and status. A blank keyword or status "All" means no filter. */
    public List<FacilityIssue> search(String keyword, String status) {
        boolean anyStatus = status == null || status.equals(ALL_STATUSES);
        boolean noKeyword = keyword == null || keyword.trim().isEmpty();
        List<FacilityIssue> result = new ArrayList<>();
        for (FacilityIssue issue : getAll()) {
            boolean statusOk = anyStatus || issue.getStatus().equalsIgnoreCase(status);
            boolean keywordOk = noKeyword || issue.matches(keyword);
            if (statusOk && keywordOk) {
                result.add(issue);
            }
        }
        return result;
    }

    /** Filters by reporter, keyword, and status. Blank reporter/keyword or status "All" means no filter. */
    public List<FacilityIssue> searchByReporter(String reporter, String keyword, String status) {
        boolean anyReporter = reporter == null || reporter.trim().isEmpty();
        String targetReporter = anyReporter ? "" : reporter.trim();
        List<FacilityIssue> result = new ArrayList<>();
        for (FacilityIssue issue : search(keyword, status)) {
            if (anyReporter || issue.getReportedBy().equalsIgnoreCase(targetReporter)) {
                result.add(issue);
            }
        }
        return result;
    }

    /** The Facilities Officer's update: change the status and add remarks. */
    public void updateIssue(String issueId, String newStatus, String remarks) {
        if (!Arrays.asList(FacilityIssue.STATUSES).contains(newStatus)) {
            throw new IllegalArgumentException("Invalid status: " + newStatus);
        }
        String cleanRemarks = remarks == null ? "" : remarks.trim();
        if (cleanRemarks.contains(FileRecord.DELIMITER)) {
            throw new IllegalArgumentException("Remarks cannot contain the ',' character.");
        }
        if (newStatus.equals(FacilityIssue.RESOLVED) && cleanRemarks.isEmpty()) {
            throw new IllegalArgumentException("Please add a remark explaining how the issue was resolved.");
        }

        List<FacilityIssue> all = getAll();
        for (FacilityIssue issue : all) {
            if (issue.getId().equals(issueId)) {
                issue.setStatus(newStatus);
                issue.setRemarks(cleanRemarks);
                save(all);
                return;
            }
        }
        throw new IllegalArgumentException("Issue " + issueId + " was not found.");
    }

    /**
     * For the Instructor module: creates a new Pending issue.
     * The Facilities Officer doesn't add issues, but sharing this method
     * keeps the file format the same on both sides.
     */
    public FacilityIssue reportIssue(String instructorId, String location, String description) {
        requireText(instructorId, "Instructor ID");
        requireText(location, "Location");
        requireText(description, "Description");

        FacilityIssue issue = new FacilityIssue(fileHandler.generateNextId(ID_PREFIX),
                instructorId.trim(), location.trim(), description.trim(),
                LocalDate.now().toString(), FacilityIssue.PENDING, "");
        List<FacilityIssue> all = getAll();
        all.add(issue);
        save(all);
        return issue;
    }

    /** For the Instructor module: updates location and description of an existing issue. */
    public void updateByInstructor(String issueId, String location, String description) {
        requireText(location, "Location");
        requireText(description, "Description");

        List<FacilityIssue> all = getAll();
        for (FacilityIssue issue : all) {
            if (issue.getId().equals(issueId)) {
                issue.setLocation(location.trim());
                issue.setDescription(description.trim());
                save(all);
                return;
            }
        }
        throw new IllegalArgumentException("Issue " + issueId + " was not found.");
    }

    /** Deletes a facility issue by ID. */
    public void delete(String issueId) {
        List<FacilityIssue> all = getAll();
        boolean removed = all.removeIf(issue -> issue.getId().equals(issueId));
        if (!removed) {
            throw new IllegalArgumentException("Issue " + issueId + " was not found.");
        }
        save(all);
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        if (value.contains(FileRecord.DELIMITER)) {
            throw new IllegalArgumentException(fieldName + " cannot contain the ',' character.");
        }
    }

    private void save(List<FacilityIssue> all) {
        if (!fileHandler.writeAll(all)) {
            throw new IllegalStateException("Could not save to " + filePath);
        }
    }
}
