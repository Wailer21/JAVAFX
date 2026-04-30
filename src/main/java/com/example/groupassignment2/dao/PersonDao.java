package com.example.groupassignment2.dao;

import com.example.groupassignment2.model.AdminAccessRecord;
import com.example.groupassignment2.model.Customer;
import com.example.groupassignment2.model.Vehicle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public class PersonDao {
    public void createPersonWithVehicle(
            Connection connection,
            AdminAccessRecord accountRecord,
            Customer customer,
            Vehicle vehicle,
            Map<String, String> roleDetails
    ) throws SQLException {
        int accessId = insertAccount(connection, accountRecord);
        insertRoleDetails(connection, accessId, accountRecord.getRoleCode(), roleDetails);
        insertRoleRecord(connection, accessId, accountRecord, customer, vehicle, roleDetails);
    }

    private void insertRoleRecord(
            Connection connection,
            int accessId,
            AdminAccessRecord accountRecord,
            Customer contact,
            Vehicle vehicle,
            Map<String, String> roleDetails
    ) throws SQLException {
        switch (accountRecord.getRoleCode()) {
            case "CUS" -> {
                int customerId = insertCustomer(connection, contact);
                insertVehicle(connection, vehicle, customerId);
            }
            case "POL" -> insertPoliceUser(connection, accessId, contact, roleDetails);
            case "WRK" -> insertWorkshopStaff(connection, accessId, contact, roleDetails);
            case "INS" -> insertInsuranceAgent(connection, accessId, contact, roleDetails);
            default -> {
            }
        }
    }

    private int insertAccount(Connection connection, AdminAccessRecord accountRecord) throws SQLException {
        String sql = """
                insert into adminaccess(user_id, role_code, user_name, login_username, login_password, organization, access_level, access_status)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                returning access_id
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountRecord.getUserId());
            statement.setString(2, accountRecord.getRoleCode());
            statement.setString(3, accountRecord.getUserName());
            statement.setString(4, accountRecord.getLoginUsername());
            statement.setString(5, accountRecord.getLoginPassword());
            statement.setString(6, accountRecord.getOrganization());
            statement.setString(7, accountRecord.getAccessLevel());
            statement.setString(8, accountRecord.getAccessStatus());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("User account could not be created.");
                }
                return resultSet.getInt("access_id");
            }
        }
    }

    private void insertRoleDetails(Connection connection, int accessId, String roleCode, Map<String, String> roleDetails) throws SQLException {
        if (roleDetails == null || roleDetails.isEmpty()) {
            return;
        }
        String sql = """
                insert into person_role_detail(access_id, role_code, detail_key, detail_value)
                values (?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Map.Entry<String, String> entry : roleDetails.entrySet()) {
                if (entry.getValue() == null || entry.getValue().isBlank()) {
                    continue;
                }
                statement.setInt(1, accessId);
                statement.setString(2, roleCode);
                statement.setString(3, entry.getKey());
                statement.setString(4, entry.getValue());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private int insertCustomer(Connection connection, Customer customer) throws SQLException {
        String sql = """
                insert into customer(name, address, phone, email)
                values (?, ?, ?, ?)
                returning customer_id
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getName());
            statement.setString(2, customer.getAddress());
            statement.setString(3, customer.getPhone());
            statement.setString(4, customer.getEmail());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Customer could not be created.");
                }
                return resultSet.getInt("customer_id");
            }
        }
    }

    private void insertVehicle(Connection connection, Vehicle vehicle, int customerId) throws SQLException {
        String sql = """
                insert into vehicle(registration_number, make, model, year, owner_id)
                values (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, vehicle.getRegistrationNumber());
            statement.setString(2, vehicle.getMake());
            statement.setString(3, vehicle.getModel());
            statement.setInt(4, vehicle.getYear());
            statement.setInt(5, customerId);
            statement.executeUpdate();
        }
    }

    private void insertPoliceUser(Connection connection, int accessId, Customer contact, Map<String, String> roleDetails) throws SQLException {
        String sql = """
                insert into police_user(access_id, full_name, phone, email, address, badge_number, rank, station_name)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accessId);
            statement.setString(2, contact.getName());
            statement.setString(3, contact.getPhone());
            statement.setString(4, contact.getEmail());
            statement.setString(5, contact.getAddress());
            statement.setString(6, roleDetails.getOrDefault("badge_number", ""));
            statement.setString(7, roleDetails.getOrDefault("rank", ""));
            statement.setString(8, roleDetails.getOrDefault("station_name", ""));
            statement.executeUpdate();
        }
    }

    private void insertWorkshopStaff(Connection connection, int accessId, Customer contact, Map<String, String> roleDetails) throws SQLException {
        String sql = """
                insert into workshop_staff(access_id, full_name, phone, email, address, workshop_name, specialization, years_experience)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accessId);
            statement.setString(2, contact.getName());
            statement.setString(3, contact.getPhone());
            statement.setString(4, contact.getEmail());
            statement.setString(5, contact.getAddress());
            statement.setString(6, roleDetails.getOrDefault("workshop_name", ""));
            statement.setString(7, roleDetails.getOrDefault("specialization", ""));
            statement.setInt(8, Integer.parseInt(roleDetails.getOrDefault("years_experience", "0")));
            statement.executeUpdate();
        }
    }

    private void insertInsuranceAgent(Connection connection, int accessId, Customer contact, Map<String, String> roleDetails) throws SQLException {
        String sql = """
                insert into insurance_agent(access_id, full_name, phone, email, address, company_name, license_number, policy_specialization)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accessId);
            statement.setString(2, contact.getName());
            statement.setString(3, contact.getPhone());
            statement.setString(4, contact.getEmail());
            statement.setString(5, contact.getAddress());
            statement.setString(6, roleDetails.getOrDefault("company_name", ""));
            statement.setString(7, roleDetails.getOrDefault("license_number", ""));
            statement.setString(8, roleDetails.getOrDefault("policy_specialization", ""));
            statement.executeUpdate();
        }
    }
}
