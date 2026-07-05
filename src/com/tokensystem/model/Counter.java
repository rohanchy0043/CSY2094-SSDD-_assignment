package com.tokensystem.model;

import java.sql.Timestamp;

public class Counter {
    private int counterId;
    private String counterName;
    private boolean isActive;
    private Timestamp createdAt;

    public Counter() {}

    public Counter(int counterId, String counterName, boolean isActive, Timestamp createdAt) {
        this.counterId = counterId;
        this.counterName = counterName;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    public int getCounterId() { return counterId; }
    public void setCounterId(int counterId) { this.counterId = counterId; }
    public String getCounterName() { return counterName; }
    public void setCounterName(String counterName) { this.counterName = counterName; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return counterName;
    }
}