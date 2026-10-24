package com.cakwei.self.defence.academy.ms;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Report {
    protected String reportTitle;
    protected LocalDateTime generatedAt;

    public Report(String reportTitle) {
        this.reportTitle = reportTitle;
        this.generatedAt = LocalDateTime.now();
    }

    public String getReportTitle() {
        return reportTitle;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public String getFormattedGeneratedAt() {
        return generatedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
   
    public abstract void generate();

    public abstract String[] getColumnNames();

    public abstract Object[][] getTableData();

    public abstract String getSummaryText();
}

