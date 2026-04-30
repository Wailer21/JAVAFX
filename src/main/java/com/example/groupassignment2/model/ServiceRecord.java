package com.example.groupassignment2.model;

import java.time.LocalDate;

public class ServiceRecord {
    private final int serviceId;
    private final int vehicleId;
    private final LocalDate serviceDate;
    private final String serviceType;
    private final String description;
    private final double cost;

    public ServiceRecord(int serviceId, int vehicleId, LocalDate serviceDate, String serviceType, String description, double cost) {
        this.serviceId = serviceId;
        this.vehicleId = vehicleId;
        this.serviceDate = serviceDate;
        this.serviceType = serviceType;
        this.description = description;
        this.cost = cost;
    }

    public int getServiceId() {
        return serviceId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getDescription() {
        return description;
    }

    public double getCost() {
        return cost;
    }
}
