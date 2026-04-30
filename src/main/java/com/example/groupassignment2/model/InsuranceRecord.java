package com.example.groupassignment2.model;

import java.time.LocalDate;

public class InsuranceRecord {
    private final int insuranceId;
    private final int vehicleId;
    private final String providerName;
    private final String policyNumber;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String insuranceStatus;

    public InsuranceRecord(int insuranceId, int vehicleId, String providerName, String policyNumber, LocalDate startDate, LocalDate endDate, String insuranceStatus) {
        this.insuranceId = insuranceId;
        this.vehicleId = vehicleId;
        this.providerName = providerName;
        this.policyNumber = policyNumber;
        this.startDate = startDate;
        this.endDate = endDate;
        this.insuranceStatus = insuranceStatus;
    }

    public int getInsuranceId() {
        return insuranceId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public String getProviderName() {
        return providerName;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getInsuranceStatus() {
        return insuranceStatus;
    }
}
