package com.tokensystem.model;

import java.sql.Timestamp;

public class Queue {
    private int queueId;
    private Token token;
    private ServiceType service;
    private int position;
    private int estimatedWaitTime; // seconds
    private Timestamp enqueuedAt;

    public Queue() {}

    public Queue(int queueId, Token token, ServiceType service, int position, int estimatedWaitTime, Timestamp enqueuedAt) {
        this.queueId = queueId;
        this.token = token;
        this.service = service;
        this.position = position;
        this.estimatedWaitTime = estimatedWaitTime;
        this.enqueuedAt = enqueuedAt;
    }

    // Getters/Setters...
    public int getQueueId() { return queueId; }
    public void setQueueId(int queueId) { this.queueId = queueId; }
    public Token getToken() { return token; }
    public void setToken(Token token) { this.token = token; }
    public ServiceType getService() { return service; }
    public void setService(ServiceType service) { this.service = service; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public int getEstimatedWaitTime() { return estimatedWaitTime; }
    public void setEstimatedWaitTime(int estimatedWaitTime) { this.estimatedWaitTime = estimatedWaitTime; }
    public Timestamp getEnqueuedAt() { return enqueuedAt; }
    public void setEnqueuedAt(Timestamp enqueuedAt) { this.enqueuedAt = enqueuedAt; }
}