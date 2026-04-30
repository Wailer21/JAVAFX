package com.example.groupassignment2.model;

import java.time.LocalDate;

public class Violation {
    private final int violationId;
    private final int vehicleId;
    private final LocalDate violationDate;
    private final String violationType;
    private final double fineAmount;
    private final String status;

    public Violation(int violationId, int vehicleId, LocalDate violationDate, String violationType, double fineAmount, String status) {
        this.violationId = violationId;
        this.vehicleId = vehicleId;
        this.violationDate = violationDate;
        this.violationType = violationType;
        this.fineAmount = fineAmount;
        this.status = status;
    }

    public int getViolationId() {
        return violationId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public LocalDate getViolationDate() {
        return violationDate;
    }

    public String getViolationType() {
        return violationType;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public String getStatus() {
        return status;
    }
}
