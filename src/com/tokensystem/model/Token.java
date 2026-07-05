package com.tokensystem.model;

import java.sql.Timestamp;

public class Token {
    public enum Status { Waiting, Called, Completed, Cancelled, NoShow }
    public enum Priority {
        Normal,
        Priority,
        Emergency,
        SeniorCitizen,
        Disabled;

        public String getDisplayName() {
            switch (this) {
                case SeniorCitizen:
                    return "Senior Citizen";
                case Disabled:
                    return "Disabled";
                case Priority:
                    return "Priority";
                case Emergency:
                    return "Emergency";
                default:
                    return "Normal";
            }
        }
    }

    private int tokenId;
    private String tokenNumber;
    private ServiceType service;
    private Timestamp generatedAt;
    private Timestamp calledAt;        // ✅ NEW
    private Timestamp completedAt;     // ✅ NEW
    private Status status;
    private Priority priority;
    private Counter counter;
    private String customerName;
    private String contact;
    private String notes;

    public Token() {}

    public Token(int tokenId, String tokenNumber, ServiceType service, Timestamp generatedAt,
                 Timestamp calledAt, Timestamp completedAt, Status status, Priority priority,
                 Counter counter, String customerName, String contact, String notes) {
        this.tokenId = tokenId;
        this.tokenNumber = tokenNumber;
        this.service = service;
        this.generatedAt = generatedAt;
        this.calledAt = calledAt;
        this.completedAt = completedAt;
        this.status = status;
        this.priority = priority;
        this.counter = counter;
        this.customerName = customerName;
        this.contact = contact;
        this.notes = notes;
    }

    // Getters and Setters
    public int getTokenId() { return tokenId; }
    public void setTokenId(int tokenId) { this.tokenId = tokenId; }

    public String getTokenNumber() { return tokenNumber; }
    public void setTokenNumber(String tokenNumber) { this.tokenNumber = tokenNumber; }

    public ServiceType getService() { return service; }
    public void setService(ServiceType service) { this.service = service; }

    public Timestamp getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Timestamp generatedAt) { this.generatedAt = generatedAt; }

    // GETTERS & SETTERS
    public Timestamp getCalledAt() { return calledAt; }
    public void setCalledAt(Timestamp calledAt) { this.calledAt = calledAt; }

    public Timestamp getCompletedAt() { return completedAt; }
    public void setCompletedAt(Timestamp completedAt) { this.completedAt = completedAt; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public Counter getCounter() { return counter; }
    public void setCounter(Counter counter) { this.counter = counter; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return tokenNumber;
    }
}