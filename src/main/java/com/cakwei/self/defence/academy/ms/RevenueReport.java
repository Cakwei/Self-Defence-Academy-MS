package com.cakwei.self.defence.academy.ms;

import com.cakwei.self.defence.academy.ms.utils.RevenueValidator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class RevenueReport extends Report {

    public static final Path DEFAULT_DB_PATH = Path.of("src/main/java/com/cakwei/self/defence/academy/ms/db/Revenue.txt");
    private static final String CSV_HEADER = "registrationId,studentName,className,fee,date";

    private String registrationId;
    private String studentName;
    private String className;
    private double fee;
    private String date; // Format: YYYY-MM-DD
    private Path dbPath;
    private int year;
    private Integer month; // 1-12, or null = whole year
    private List<RevenueReport> filteredRecords;
    private int totalRegistrations;
    private double totalRevenue;

    public RevenueReport() {
        this(LocalDate.now().getYear(), null, DEFAULT_DB_PATH);
    }

    public RevenueReport(Path dbPath) {
        this(LocalDate.now().getYear(), null, dbPath);
    }

    public RevenueReport(int year) {
        this(year, null, DEFAULT_DB_PATH);
    }

    public RevenueReport(int year, Integer month) {
        this(year, month, DEFAULT_DB_PATH);
    }

    public RevenueReport(int year, Integer month, Path dbPath) {
        super(month == null ? year + " Annual Revenue Report" : year + "-" + String.format("%02d", month) + " Monthly Revenue Report");
        this.year = year;
        this.month = month;
        this.dbPath = (dbPath != null) ? dbPath : DEFAULT_DB_PATH;
        this.filteredRecords = new ArrayList<>();
        this.totalRegistrations = 0;
        this.totalRevenue = 0.0;
    }

    public RevenueReport(String registrationId, String studentName, String className, double fee, String date) {
        super("Revenue Transaction Record");
        this.registrationId = registrationId;
        this.studentName = studentName;
        this.className = className;
        this.fee = fee;
        this.date = date;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String toCsvLine() {
        return String.format(Locale.US, "%s,%s,%s,%.2f,%s%n", registrationId, studentName, className, fee, date);
    }

    public static RevenueReport fromCsvLine(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] parts = line.split(",");
        if (parts.length < 5) {
            return null;
        }
        try {
            double feeVal = Double.parseDouble(parts[3].trim());
            return new RevenueReport(parts[0].trim(), parts[1].trim(), parts[2].trim(), feeVal, parts[4].trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public void setPeriod(int year, Integer month) {
        this.year = year;
        this.month = month;
        this.reportTitle = (month == null)
                ? year + " Annual Revenue Report"
                : year + "-" + String.format("%02d", month) + " Monthly Revenue Report";
    }

    @Override
    public void generate() {
        filteredRecords = new ArrayList<>();
        totalRevenue = 0.0;

        List<RevenueReport> allRecords = loadAllRecords();

        for (RevenueReport record : allRecords) {
            if (matchesPeriod(record.getDate())) {
                filteredRecords.add(record);
                totalRevenue += record.getFee();
            }
        }

        totalRegistrations = filteredRecords.size();
    }

    private boolean matchesPeriod(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) {
            return false;
        }

        try {
            LocalDate parsedDate = LocalDate.parse(dateStr.trim());
            if (parsedDate.getYear() != this.year) {
                return false;
            }
            if (this.month != null && parsedDate.getMonthValue() != this.month) {
                return false;
            }
            return true;
        } catch (DateTimeParseException e) {
            String clean = dateStr.trim();
            if (!clean.startsWith(String.valueOf(year))) {
                return false;
            }
            if (month != null) {
                String monthPrefix = String.format("%04d-%02d", year, month);
                return clean.startsWith(monthPrefix);
            }
            return true;
        }
    }

    public List<RevenueReport> loadAllRecords() {
        List<RevenueReport> records = new ArrayList<>();
        Path targetPath = (dbPath != null) ? dbPath : DEFAULT_DB_PATH;
        if (!Files.exists(targetPath)) {
            return records;
        }

        try {
            List<String> lines = Files.readAllLines(targetPath);
            for (String line : lines) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    if (parts[0].equalsIgnoreCase("registrationId")) {
                        continue; // Skip CSV header
                    }
                    RevenueReport r = fromCsvLine(line);
                    if (r != null) {
                        records.add(r);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to read revenue database file: " + e.getMessage());
        }

        return records;
    }

    private static void validateRecordFields(RevenueReport record) {
        String error = RevenueValidator.validateRecord(
                record.getRegistrationId(), record.getStudentName(), record.getClassName());
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
    }

    public void saveRecord(RevenueReport record) throws IllegalArgumentException, IOException {
        validateRecordFields(record);
        Path targetPath = (dbPath != null) ? dbPath : DEFAULT_DB_PATH;
        if (targetPath.getParent() != null && !Files.exists(targetPath.getParent())) {
            Files.createDirectories(targetPath.getParent());
        }
        if (!Files.exists(targetPath)) {
            Files.writeString(targetPath, CSV_HEADER + System.lineSeparator(), StandardOpenOption.CREATE);
        }
        Files.writeString(targetPath, record.toCsvLine(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public boolean deleteRecord(String registrationId) throws IOException {
        if (registrationId == null || registrationId.isBlank()) {
            return false;
        }

        Path targetPath = (dbPath != null) ? dbPath : DEFAULT_DB_PATH;
        if (!Files.exists(targetPath)) {
            return false;
        }

        List<RevenueReport> records = loadAllRecords();
        boolean removed = records.removeIf(r -> registrationId.equalsIgnoreCase(r.getRegistrationId()));
        if (removed) {
            saveAllRecords(records, targetPath);
        }
        return removed;
    }

    public boolean updateRecord(RevenueReport updatedRecord) throws IllegalArgumentException, IOException {
        if (updatedRecord == null || updatedRecord.getRegistrationId() == null) {
            return false;
        }
        validateRecordFields(updatedRecord);

        Path targetPath = (dbPath != null) ? dbPath : DEFAULT_DB_PATH;
        if (!Files.exists(targetPath)) {
            return false;
        }

        List<RevenueReport> records = loadAllRecords();
        boolean found = false;
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getRegistrationId().equalsIgnoreCase(updatedRecord.getRegistrationId())) {
                records.set(i, updatedRecord);
                found = true;
                break;
            }
        }
        if (found) {
            saveAllRecords(records, targetPath);
        }
        return found;
    }

    private void saveAllRecords(List<RevenueReport> records, Path targetPath) throws IOException {
        if (targetPath.getParent() != null && !Files.exists(targetPath.getParent())) {
            Files.createDirectories(targetPath.getParent());
        }
        StringBuilder sb = new StringBuilder(CSV_HEADER).append(System.lineSeparator());
        for (RevenueReport r : records) {
            sb.append(r.toCsvLine());
        }
        Files.writeString(targetPath, sb.toString(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @Override
    public String[] getColumnNames() {
        return new String[]{"Registration ID", "Student Name", "Class Name", "Fee ($)", "Date"};
    }

    @Override
    public Object[][] getTableData() {
        Object[][] data = new Object[filteredRecords.size()][5];
        for (int i = 0; i < filteredRecords.size(); i++) {
            RevenueReport record = filteredRecords.get(i);
            data[i][0] = record.getRegistrationId();
            data[i][1] = record.getStudentName();
            data[i][2] = record.getClassName();
            data[i][3] = String.format("%.2f", record.getFee());
            data[i][4] = record.getDate();
        }
        return data;
    }

    @Override
    public String getSummaryText() {
        String periodDesc = (month == null) ? String.valueOf(year) : String.format("%02d/%04d", month, year);
        return String.format("Period: %s | Total Class Registrations: %d | Total Revenue: $%.2f",
                periodDesc, totalRegistrations, totalRevenue);
    }

    public List<RevenueReport> getFilteredRecords() {
        return filteredRecords;
    }

    public int getTotalRegistrations() {
        return totalRegistrations;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public int getYear() {
        return year;
    }

    public Integer getMonth() {
        return month;
    }
}
