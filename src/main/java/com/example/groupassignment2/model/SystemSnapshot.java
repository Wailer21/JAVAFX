package com.example.groupassignment2.model;

import java.util.List;

public class SystemSnapshot {
    private final List<AdminAccessRecord> adminAccessRecords;
    private final List<InsuranceRecord> insuranceRecords;
    private final List<Vehicle> vehicles;
    private final List<ServiceRecord> serviceRecords;
    private final List<Customer> customers;
    private final List<CustomerQuery> customerQueries;
    private final List<InsuranceClaim> insuranceClaims;
    private final List<PoliceReport> policeReports;
    private final List<Violation> violations;
    private final List<VehicleOwnerView> vehicleOwnerViews;
    private final boolean databaseConnected;
    private final String dataSourceMessage;

    public SystemSnapshot(
            List<AdminAccessRecord> adminAccessRecords,
            List<InsuranceRecord> insuranceRecords,
            List<Vehicle> vehicles,
            List<ServiceRecord> serviceRecords,
            List<Customer> customers,
            List<CustomerQuery> customerQueries,
            List<InsuranceClaim> insuranceClaims,
            List<PoliceReport> policeReports,
            List<Violation> violations,
            List<VehicleOwnerView> vehicleOwnerViews,
            boolean databaseConnected,
            String dataSourceMessage) {
        this.adminAccessRecords = adminAccessRecords;
        this.insuranceRecords = insuranceRecords;
        this.vehicles = vehicles;
        this.serviceRecords = serviceRecords;
        this.customers = customers;
        this.customerQueries = customerQueries;
        this.insuranceClaims = insuranceClaims;
        this.policeReports = policeReports;
        this.violations = violations;
        this.vehicleOwnerViews = vehicleOwnerViews;
        this.databaseConnected = databaseConnected;
        this.dataSourceMessage = dataSourceMessage;
    }

    public List<AdminAccessRecord> getAdminAccessRecords() {
        return adminAccessRecords;
    }

    public List<InsuranceRecord> getInsuranceRecords() {
        return insuranceRecords;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public List<ServiceRecord> getServiceRecords() {
        return serviceRecords;
    }

    public List<Customer> getCustomers() {
        return customers;
    }

    public List<CustomerQuery> getCustomerQueries() {
        return customerQueries;
    }

    public List<InsuranceClaim> getInsuranceClaims() {
        return insuranceClaims;
    }

    public List<PoliceReport> getPoliceReports() {
        return policeReports;
    }

    public List<Violation> getViolations() {
        return violations;
    }

    public List<VehicleOwnerView> getVehicleOwnerViews() {
        return vehicleOwnerViews;
    }

    public boolean isDatabaseConnected() {
        return databaseConnected;
    }

    public String getDataSourceMessage() {
        return dataSourceMessage;
    }
}
