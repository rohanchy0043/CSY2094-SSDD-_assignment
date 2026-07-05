package com.tokensystem.model;

import java.sql.Timestamp;

public class ServiceType {
    private int serviceId;
    private String serviceCode;
    private String serviceName;
    private boolean isActive;
    private boolean isSuspended;      // new field
    private Timestamp createdAt;

    public ServiceType() {}

    public ServiceType(int serviceId, String serviceCode, String serviceName, boolean isActive, boolean isSuspended, Timestamp createdAt) {
        this.serviceId = serviceId;
        this.serviceCode = serviceCode;
        this.serviceName = serviceName;
        this.isActive = isActive;
        this.isSuspended = isSuspended;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public String getServiceCode() { return serviceCode; }
    public void setServiceCode(String serviceCode) { this.serviceCode = serviceCode; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public boolean isSuspended() { return isSuspended; }
    public void setSuspended(boolean suspended) { isSuspended = suspended; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return serviceName + " (" + serviceCode + ")";
    }
}