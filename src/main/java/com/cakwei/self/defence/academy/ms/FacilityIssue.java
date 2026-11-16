package com.cakwei.self.defence.academy.ms;

/**
 * A facility problem reported by an instructor, stored in FacilityIssues.txt.
 * File format: IssueID,ReportedBy,Location,Description,DateReported,Status,Remarks
 */
public class FacilityIssue implements FileRecord {

    public static final String PENDING = "Pending";
    public static final String IN_PROGRESS = "In Progress";
    public static final String RESOLVED = "Resolved";
    public static final String[] STATUSES = {PENDING, IN_PROGRESS, RESOLVED};

    private String issueId;
    private String reportedBy;
    private String location;
    private String description;
    private String dateReported;
    private String status;
    private String remarks;

    public FacilityIssue(String issueId, String reportedBy, String location, String description,
                         String dateReported, String status, String remarks) {
        this.issueId = issueId;
        this.reportedBy = reportedBy;
        this.location = location;
        this.description = description;
        this.dateReported = dateReported;
        this.status = status;
        this.remarks = remarks;
    }

    /** Rebuilds a FacilityIssue from one line of the file. Returns null if the line is broken. */
    public static FacilityIssue fromFileString(String line) {
        String[] parts = line.split(java.util.regex.Pattern.quote(DELIMITER), -1);
        if (parts.length < 6 || "issueId".equalsIgnoreCase(parts[0].trim())) {
            return null;
        }
        String remarks = parts.length >= 7 ? parts[6].trim() : "";
        return new FacilityIssue(parts[0].trim(), parts[1].trim(), parts[2].trim(),
                parts[3].trim(), parts[4].trim(), parts[5].trim(), remarks);
    }

    @Override
    public String getId() {
        return issueId;
    }

    @Override
    public String toFileString() {
        return String.join(DELIMITER, issueId, reportedBy, location, description,
                dateReported, status, remarks);
    }

    /** True if the keyword appears in any text field (case-insensitive) */
    public boolean matches(String keyword) {
        String k = keyword.toLowerCase().trim();
        return issueId.toLowerCase().contains(k)
                || reportedBy.toLowerCase().contains(k)
                || location.toLowerCase().contains(k)
                || description.toLowerCase().contains(k)
                || status.toLowerCase().contains(k)
                || remarks.toLowerCase().contains(k);
    }

    public Object[] toTableRow() {
        return new Object[]{issueId, reportedBy, location, description, dateReported, status, remarks};
    }

    public String getReportedBy() { return reportedBy; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDateReported() { return dateReported; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    @Override
    public String toString() {
        return issueId + " - " + location + " (" + status + ")";
    }
}
