package com.tokensystem.model;

import java.sql.Timestamp;

public class AuditLog {
    private int logId;
    private User user;
    private String action;
    private String description;
    private String ipAddress;
    private Timestamp createdAt;

    public AuditLog() {}

    public AuditLog(int logId, User user, String action, String description, String ipAddress, Timestamp createdAt) {
        this.logId = logId;
        this.user = user;
        this.action = action;
        this.description = description;
        this.ipAddress = ipAddress;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}