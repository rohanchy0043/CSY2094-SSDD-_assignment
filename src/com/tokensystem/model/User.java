package com.tokensystem.model;

import java.sql.Timestamp;

public class User {
    private int userId;
    private String username;
    private String passwordHash;
    private String fullName;
    private Role role;
    private boolean isActive;
    private Timestamp createdAt;
    private Timestamp lastLogin;
    private int failedAttempts;
    private Timestamp lockedUntil;
    private Integer assignedCounterId; // nullable for Admin/Supervisor

    // Constructors
    public User() {}

    public User(int userId, String username, String passwordHash, String fullName, Role role, boolean isActive,
                Timestamp createdAt, Timestamp lastLogin, int failedAttempts, Timestamp lockedUntil) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.lastLogin = lastLogin;
        this.failedAttempts = failedAttempts;
        this.lockedUntil = lockedUntil;
    }

    // Getters and Setters
    // (all fields with standard naming)
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getLastLogin() { return lastLogin; }
    public void setLastLogin(Timestamp lastLogin) { this.lastLogin = lastLogin; }
    public int getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }
    public Timestamp getLockedUntil() { return lockedUntil; }
    public void setLockedUntil(Timestamp lockedUntil) { this.lockedUntil = lockedUntil; }

    public Integer getAssignedCounterId() { return assignedCounterId; }
    public void setAssignedCounterId(Integer assignedCounterId) { this.assignedCounterId = assignedCounterId; }

    @Override
    public String toString() {
        return fullName + " (" + username + ")";
    }
}