package com.example.groupassignment2.service;

import com.example.groupassignment2.model.AdminAccessRecord;
import com.example.groupassignment2.model.Customer;
import com.example.groupassignment2.model.InsuranceRecord;
import com.example.groupassignment2.model.ServiceRecord;
import com.example.groupassignment2.model.SystemSnapshot;
import com.example.groupassignment2.model.Vehicle;
import com.example.groupassignment2.model.Violation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class ReportFileService {
    public Path exportSnapshot(SystemSnapshot snapshot) throws IOException {
        Path output = Path.of("vehicle-system-report.txt").toAbsolutePath();

        StringBuilder builder = new StringBuilder();
        builder.append("Vehicle Identification System Report").append(System.lineSeparator());
        builder.append("Generated: ")
                .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                .append(System.lineSeparator());
        builder.append("Source: ").append(snapshot.getDataSourceMessage()).append(System.lineSeparator()).append(System.lineSeparator());
        builder.append("Admin Access Records: ").append(snapshot.getAdminAccessRecords().size()).append(System.lineSeparator());
        builder.append("Insurance Records: ").append(snapshot.getInsuranceRecords().size()).append(System.lineSeparator());
        builder.append("Vehicles: ").append(snapshot.getVehicles().size()).append(System.lineSeparator());
        builder.append("Police Violations: ").append(snapshot.getViolations().size()).append(System.lineSeparator()).append(System.lineSeparator());

        builder.append("Issued User IDs").append(System.lineSeparator());
        for (AdminAccessRecord accessRecord : snapshot.getAdminAccessRecords()) {
            builder.append("- ")
                    .append(accessRecord.getUserId())
                    .append(" | ")
                    .append(accessRecord.getUserName())
                    .append(" | ")
                    .append(accessRecord.getAccessLevel())
                    .append(" | ")
                    .append(accessRecord.getAccessStatus())
                    .append(System.lineSeparator());
        }
        builder.append(System.lineSeparator());

        for (Vehicle vehicle : snapshot.getVehicles()) {
            builder.append("Vehicle: ")
                    .append(vehicle.getRegistrationNumber())
                    .append(" | ")
                    .append(vehicle.getDisplayName())
                    .append(System.lineSeparator());

            Optional<Customer> owner = snapshot.getCustomers().stream()
                    .filter(customer -> customer.getCustomerId() == vehicle.getOwnerId())
                    .findFirst();
            owner.ifPresent(customer -> builder.append("Owner: ")
                    .append(customer.getName())
                    .append(" | ")
                    .append(customer.getPhone())
                    .append(" | ")
                    .append(customer.getEmail())
                    .append(System.lineSeparator()));

            snapshot.getServiceRecords().stream()
                    .filter(serviceRecord -> serviceRecord.getVehicleId() == vehicle.getVehicleId())
                    .findFirst()
                    .ifPresent(serviceRecord -> appendServiceLine(builder, serviceRecord));

            snapshot.getInsuranceRecords().stream()
                    .filter(insuranceRecord -> insuranceRecord.getVehicleId() == vehicle.getVehicleId())
                    .findFirst()
                    .ifPresent(insuranceRecord -> appendInsuranceLine(builder, insuranceRecord));

            builder.append(System.lineSeparator());
        }

        builder.append("Violation Summary").append(System.lineSeparator());
        for (Violation violation : snapshot.getViolations()) {
            builder.append("- Vehicle ")
                    .append(violation.getVehicleId())
                    .append(" | ")
                    .append(violation.getViolationType())
                    .append(" | ")
                    .append(violation.getStatus())
                    .append(" | ")
                    .append(String.format("R%.2f", violation.getFineAmount()))
                    .append(System.lineSeparator());
        }

        Files.writeString(output, builder.toString());
        return output;
    }

    private void appendServiceLine(StringBuilder builder, ServiceRecord serviceRecord) {
        builder.append("Last service: ")
                .append(serviceRecord.getServiceType())
                .append(" on ")
                .append(serviceRecord.getServiceDate())
                .append(" costing ")
                .append(String.format("R%.2f", serviceRecord.getCost()))
                .append(System.lineSeparator());
    }

    private void appendInsuranceLine(StringBuilder builder, InsuranceRecord insuranceRecord) {
        builder.append("Insurance: ")
                .append(insuranceRecord.getProviderName())
                .append(" | ")
                .append(insuranceRecord.getPolicyNumber())
                .append(" | ")
                .append(insuranceRecord.getInsuranceStatus())
                .append(System.lineSeparator());
    }
}
