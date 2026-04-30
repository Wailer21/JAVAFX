package com.example.groupassignment2.model;

import java.time.LocalDate;

public class InsuranceClaim {
    private final int claimId;
    private final int customerId;
    private final int vehicleId;
    private final LocalDate reportDate;
    private final String problemType;
    private final String description;
    private final String status;

    public InsuranceClaim(int claimId, int customerId, int vehicleId, LocalDate reportDate, String problemType, String description, String status) {
        this.claimId = claimId;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.reportDate = reportDate;
        this.problemType = problemType;
        this.description = description;
        this.status = status;
    }

    public int getClaimId() {
        return claimId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public String getProblemType() {
        return problemType;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }
}
