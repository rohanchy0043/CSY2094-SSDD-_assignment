package com.tokensystem.model;

import java.sql.Timestamp;

public class Report {
    private int reportId;
    private String reportName;
    private String reportType;
    private User generatedBy;
    private Timestamp generatedAt;
    private String filePath;

    public Report() {}

    public Report(int reportId, String reportName, String reportType, User generatedBy, Timestamp generatedAt, String filePath) {
        this.reportId = reportId;
        this.reportName = reportName;
        this.reportType = reportType;
        this.generatedBy = generatedBy;
        this.generatedAt = generatedAt;
        this.filePath = filePath;
    }

    // Getters/Setters...
    public int getReportId() { return reportId; }
    public void setReportId(int reportId) { this.reportId = reportId; }
    public String getReportName() { return reportName; }
    public void setReportName(String reportName) { this.reportName = reportName; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public User getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(User generatedBy) { this.generatedBy = generatedBy; }
    public Timestamp getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Timestamp generatedAt) { this.generatedAt = generatedAt; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}