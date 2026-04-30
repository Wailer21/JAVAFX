package com.example.groupassignment2.model;

import java.time.LocalDate;

public class PoliceReport {
    private final int reportId;
    private final int vehicleId;
    private final LocalDate reportDate;
    private final String reportType;
    private final String description;
    private final String officerName;

    public PoliceReport(int reportId, int vehicleId, LocalDate reportDate, String reportType, String description, String officerName) {
        this.reportId = reportId;
        this.vehicleId = vehicleId;
        this.reportDate = reportDate;
        this.reportType = reportType;
        this.description = description;
        this.officerName = officerName;
    }

    public int getReportId() {
        return reportId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public String getReportType() {
        return reportType;
    }

    public String getDescription() {
        return description;
    }

    public String getOfficerName() {
        return officerName;
    }
}
