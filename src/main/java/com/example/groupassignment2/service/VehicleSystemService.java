package com.example.groupassignment2.service;

import com.example.groupassignment2.model.AdminAccessRecord;
import com.example.groupassignment2.model.Customer;
import com.example.groupassignment2.model.CustomerQuery;
import com.example.groupassignment2.model.InsuranceRecord;
import com.example.groupassignment2.model.PoliceReport;
import com.example.groupassignment2.model.ServiceRecord;
import com.example.groupassignment2.model.SystemSnapshot;
import com.example.groupassignment2.model.Vehicle;
import com.example.groupassignment2.model.VehicleOwnerView;
import com.example.groupassignment2.model.Violation;
import com.example.groupassignment2.util.DatabaseManager;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

public class VehicleSystemService {
    private static final Logger LOGGER = Logger.getLogger(VehicleSystemService.class.getName());
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+() -]{7,30}$");

    private final DatabaseManager databaseManager = new DatabaseManager();

    public SystemSnapshot loadSnapshot() {
        try (Connection connection = databaseManager.getConnection()) {
            ensureAdminAccessSchema(connection);
            ensureCustomerQuerySchema(connection);
            ensureDatabaseViews(connection);

            List<AdminAccessRecord> adminAccessRecords = fetchAdminAccessRecords(connection);
            List<InsuranceRecord> insuranceRecords = fetchInsuranceRecords(connection);
            List<Vehicle> vehicles = fetchVehicles(connection);
            List<ServiceRecord> serviceRecords = fetchServiceRecords(connection);
            List<Customer> customers = fetchCustomers(connection);
            List<CustomerQuery> customerQueries = fetchCustomerQueries(connection);
            List<PoliceReport> policeReports = fetchPoliceReports(connection);
            List<Violation> violations = fetchViolationsFromView(connection);
            List<VehicleOwnerView> vehicleOwnerViews = fetchVehicleOwnerViews(connection);

            return new SystemSnapshot(
                    adminAccessRecords,
                    insuranceRecords,
                    vehicles,
                    serviceRecords,
                    customers,
                    customerQueries,
                    policeReports,
                    violations,
                    vehicleOwnerViews,
                    true,
                    "Connected to PostgreSQL using JDBC"
            );
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load PostgreSQL system snapshot", exception);
            return emptySnapshot("Database unavailable. Reason: " + exception.getMessage());
        }
    }

    private SystemSnapshot emptySnapshot(String message) {
        return new SystemSnapshot(
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                false,
                message
        );
    }

    private void ensureAdminAccessSchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    alter table adminaccess
                    add column if not exists role_code varchar(10)
                    """);
            statement.execute("""
                    alter table adminaccess
                    add column if not exists login_username varchar(60)
                    """);
            statement.execute("""
                    alter table adminaccess
                    add column if not exists login_password varchar(120)
                    """);
        }
    }

    private void ensureCustomerQuerySchema(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    alter table customerquery
                    add column if not exists status varchar(20) not null default 'Pending'
                    """);
        }
    }

    private void ensureDatabaseViews(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    create or replace view vehicle_owner_overview as
                    select
                        v.registration_number,
                        concat(v.year, ' ', v.make, ' ', v.model) as vehicle_name,
                        c.name as owner_name,
                        c.phone,
                        coalesce(i.insurance_status, 'Unknown') as insurance_status,
                        c.email
                    from vehicle v
                    join customer c on c.customer_id = v.owner_id
                    left join insurancerecord i on i.vehicle_id = v.vehicle_id
                    """);
            statement.execute("""
                    create or replace view insurance_tracking_overview as
                    select
                        i.insurance_id,
                        i.vehicle_id,
                        v.registration_number,
                        concat(v.year, ' ', v.make, ' ', v.model) as vehicle_name,
                        c.name as owner_name,
                        i.provider_name,
                        i.policy_number,
                        i.start_date,
                        i.end_date,
                        i.insurance_status
                    from insurancerecord i
                    join vehicle v on v.vehicle_id = i.vehicle_id
                    join customer c on c.customer_id = v.owner_id
                    """);
            statement.execute("""
                    create or replace view police_vehicle_case_overview as
                    select
                        v.vehicle_id,
                        v.registration_number,
                        concat(v.year, ' ', v.make, ' ', v.model) as vehicle_name,
                        c.name as owner_name,
                        c.phone,
                        c.email,
                        count(distinct pr.report_id) as report_count,
                        count(distinct vi.violation_id) as violation_count,
                        count(distinct vi.violation_id) filter (where lower(vi.status) = 'unpaid') as unpaid_violation_count
                    from vehicle v
                    join customer c on c.customer_id = v.owner_id
                    left join policereport pr on pr.vehicle_id = v.vehicle_id
                    left join violation vi on vi.vehicle_id = v.vehicle_id
                    group by v.vehicle_id, v.registration_number, v.year, v.make, v.model, c.name, c.phone, c.email
                    """);
        }
    }

    private List<Vehicle> fetchVehicles(Connection connection) throws SQLException {
        String sql = "select vehicle_id, registration_number, make, model, year, owner_id from vehicle order by vehicle_id";
        List<Vehicle> vehicles = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                vehicles.add(new Vehicle(
                        resultSet.getInt("vehicle_id"),
                        resultSet.getString("registration_number"),
                        resultSet.getString("make"),
                        resultSet.getString("model"),
                        resultSet.getInt("year"),
                        resultSet.getInt("owner_id")
                ));
            }
        }
        return vehicles;
    }

    private List<AdminAccessRecord> fetchAdminAccessRecords(Connection connection) throws SQLException {
        String sql = """
                select access_id, user_id, coalesce(role_code, split_part(user_id, '-', 1)) as role_code,
                       user_name, coalesce(login_username, lower(replace(user_name, ' ', ''))) as login_username,
                       coalesce(login_password, 'changeme123') as login_password,
                       organization, access_level, access_status
                from adminaccess
                order by access_id
                """;
        List<AdminAccessRecord> records = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                records.add(new AdminAccessRecord(
                        resultSet.getInt("access_id"),
                        resultSet.getString("user_id"),
                        resultSet.getString("role_code"),
                        resultSet.getString("user_name"),
                        resultSet.getString("login_username"),
                        resultSet.getString("login_password"),
                        resultSet.getString("organization"),
                        resultSet.getString("access_level"),
                        resultSet.getString("access_status")
                ));
            }
        }
        return records;
    }

    public AdminAccessRecord createAdminAccessRecord(AdminAccessRecord record) throws SQLException {
        try (Connection connection = databaseManager.getConnection()) {
            ensureAdminAccessSchema(connection);
            syncAdminAccessSequence(connection);
            String sql = "{ call grant_user_access(?, ?, ?, ?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setString(1, record.getUserId());
                statement.setString(2, record.getRoleCode());
                statement.setString(3, record.getUserName());
                statement.setString(4, record.getLoginUsername());
                statement.setString(5, record.getLoginPassword());
                statement.setString(6, record.getOrganization());
                statement.setString(7, record.getAccessLevel());
                statement.setString(8, record.getAccessStatus());
                statement.execute();
            }

            String fetchSql = """
                    select access_id, user_id, role_code, user_name, login_username, login_password, organization, access_level, access_status
                    from adminaccess
                    where user_id = ?
                    """;
            try (PreparedStatement fetchStatement = connection.prepareStatement(fetchSql)) {
                fetchStatement.setString(1, record.getUserId());
                try (ResultSet resultSet = fetchStatement.executeQuery()) {
                    if (resultSet.next()) {
                        return new AdminAccessRecord(
                                resultSet.getInt("access_id"),
                                resultSet.getString("user_id"),
                                resultSet.getString("role_code"),
                                resultSet.getString("user_name"),
                                resultSet.getString("login_username"),
                                resultSet.getString("login_password"),
                                resultSet.getString("organization"),
                                resultSet.getString("access_level"),
                                resultSet.getString("access_status")
                        );
                    }
                }
            }
        }
        throw new SQLException("Could not create the user account.");
    }

    public void createCustomerAccountWithVehicle(
            AdminAccessRecord accountRecord,
            Customer customer,
            Vehicle vehicle
    ) throws SQLException {
        try (Connection connection = databaseManager.getConnection()) {
            ensureAdminAccessSchema(connection);
            connection.setAutoCommit(false);
            try {
                syncAdminAccessSequence(connection);
                syncCustomerSequence(connection);
                syncVehicleSequence(connection);

                String accountSql = """
                        insert into adminaccess(user_id, role_code, user_name, login_username, login_password, organization, access_level, access_status)
                        values (?, ?, ?, ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement accountStatement = connection.prepareStatement(accountSql)) {
                    accountStatement.setString(1, accountRecord.getUserId());
                    accountStatement.setString(2, accountRecord.getRoleCode());
                    accountStatement.setString(3, accountRecord.getUserName());
                    accountStatement.setString(4, accountRecord.getLoginUsername());
                    accountStatement.setString(5, accountRecord.getLoginPassword());
                    accountStatement.setString(6, accountRecord.getOrganization());
                    accountStatement.setString(7, accountRecord.getAccessLevel());
                    accountStatement.setString(8, accountRecord.getAccessStatus());
                    accountStatement.executeUpdate();
                }

                int customerId;
                String customerSql = """
                        insert into customer(name, address, phone, email)
                        values (?, ?, ?, ?)
                        returning customer_id
                        """;
                try (PreparedStatement customerStatement = connection.prepareStatement(customerSql)) {
                    customerStatement.setString(1, customer.getName());
                    customerStatement.setString(2, customer.getAddress());
                    customerStatement.setString(3, customer.getPhone());
                    customerStatement.setString(4, customer.getEmail());
                    try (ResultSet resultSet = customerStatement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Customer could not be created.");
                        }
                        customerId = resultSet.getInt("customer_id");
                    }
                }

                String vehicleSql = """
                        insert into vehicle(registration_number, make, model, year, owner_id)
                        values (?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement vehicleStatement = connection.prepareStatement(vehicleSql)) {
                    vehicleStatement.setString(1, vehicle.getRegistrationNumber());
                    vehicleStatement.setString(2, vehicle.getMake());
                    vehicleStatement.setString(3, vehicle.getModel());
                    vehicleStatement.setInt(4, vehicle.getYear());
                    vehicleStatement.setInt(5, customerId);
                    vehicleStatement.executeUpdate();
                }

                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void createCustomerWithVehicle(Customer customer, Vehicle vehicle) throws SQLException {
        validateCustomer(customer);
        validateVehicle(vehicle);
        try (Connection connection = databaseManager.getConnection()) {
            syncCustomerSequence(connection);
            syncVehicleSequence(connection);
            String sql = "{ call create_customer_with_vehicle(?, ?, ?, ?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setString(1, customer.getName());
                statement.setString(2, customer.getAddress());
                statement.setString(3, customer.getPhone());
                statement.setString(4, customer.getEmail());
                statement.setString(5, vehicle.getRegistrationNumber());
                statement.setString(6, vehicle.getMake());
                statement.setString(7, vehicle.getModel());
                statement.setInt(8, vehicle.getYear());
                statement.execute();
            }
        }
    }

    public void createVehicleForExistingCustomer(Vehicle vehicle) throws SQLException {
        validateVehicle(vehicle);
        try (Connection connection = databaseManager.getConnection()) {
            syncVehicleSequence(connection);
            String sql = "{ call add_vehicle(?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setString(1, vehicle.getRegistrationNumber());
                statement.setString(2, vehicle.getMake());
                statement.setString(3, vehicle.getModel());
                statement.setInt(4, vehicle.getYear());
                statement.setInt(5, vehicle.getOwnerId());
                statement.executeUpdate();
            }
        }
    }

    public void updateVehicle(Vehicle vehicle) throws SQLException {
        validateVehicle(vehicle);
        try (Connection connection = databaseManager.getConnection()) {
            String sql = "{ call update_vehicle(?, ?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setInt(1, vehicle.getVehicleId());
                statement.setString(2, vehicle.getRegistrationNumber());
                statement.setString(3, vehicle.getMake());
                statement.setString(4, vehicle.getModel());
                statement.setInt(5, vehicle.getYear());
                statement.setInt(6, vehicle.getOwnerId());
                statement.execute();
            }
        }
    }

    public void createCustomerQuery(CustomerQuery query) throws SQLException {
        requireText(query.getQueryText(), "Query text is required.");
        try (Connection connection = databaseManager.getConnection()) {
            syncCustomerQuerySequence(connection);
            String sql = "{ call add_customer_query(?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setInt(1, query.getCustomerId());
                statement.setInt(2, query.getVehicleId());
                statement.setDate(3, Date.valueOf(query.getQueryDate()));
                statement.setString(4, query.getQueryText());
                statement.setString(5, query.getResponseText());
                statement.executeUpdate();
            }
        }
    }

    public void createServiceRecord(ServiceRecord record) throws SQLException {
        requireText(record.getServiceType(), "Service type is required.");
        if (record.getCost() < 0) {
            throw new SQLException("Service cost cannot be negative.");
        }
        try (Connection connection = databaseManager.getConnection()) {
            syncServiceRecordSequence(connection);
            String sql = "{ call log_service_record(?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setInt(1, record.getVehicleId());
                statement.setDate(2, Date.valueOf(record.getServiceDate()));
                statement.setString(3, record.getServiceType());
                statement.setString(4, record.getDescription());
                statement.setDouble(5, record.getCost());
                statement.executeUpdate();
            }
        }
    }

    public void createInsuranceRecord(InsuranceRecord record) throws SQLException {
        validateInsuranceRecord(record);
        try (Connection connection = databaseManager.getConnection()) {
            syncInsuranceSequence(connection);
            String sql = "{ call add_insurance_record(?, ?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setInt(1, record.getVehicleId());
                statement.setString(2, record.getProviderName());
                statement.setString(3, record.getPolicyNumber());
                statement.setDate(4, Date.valueOf(record.getStartDate()));
                statement.setDate(5, Date.valueOf(record.getEndDate()));
                statement.setString(6, record.getInsuranceStatus());
                statement.executeUpdate();
            }
        }
    }

    public void updateInsuranceRecord(InsuranceRecord record) throws SQLException {
        validateInsuranceRecord(record);
        try (Connection connection = databaseManager.getConnection()) {
            String sql = "{ call update_insurance_record(?, ?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setInt(1, record.getInsuranceId());
                statement.setString(2, record.getProviderName());
                statement.setString(3, record.getPolicyNumber());
                statement.setDate(4, Date.valueOf(record.getStartDate()));
                statement.setDate(5, Date.valueOf(record.getEndDate()));
                statement.setString(6, record.getInsuranceStatus());
                statement.executeUpdate();
            }
        }
    }

    public void createPoliceReport(PoliceReport report) throws SQLException {
        requireText(report.getReportType(), "Report type is required.");
        requireText(report.getOfficerName(), "Officer name is required.");
        try (Connection connection = databaseManager.getConnection()) {
            syncPoliceReportSequence(connection);
            String sql = "{ call add_police_report(?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setInt(1, report.getVehicleId());
                statement.setDate(2, Date.valueOf(report.getReportDate()));
                statement.setString(3, report.getReportType());
                statement.setString(4, report.getDescription());
                statement.setString(5, report.getOfficerName());
                statement.executeUpdate();
            }
        }
    }

    public void createViolation(Violation violation) throws SQLException {
        requireText(violation.getViolationType(), "Violation type is required.");
        if (violation.getFineAmount() < 0) {
            throw new SQLException("Fine amount cannot be negative.");
        }
        if (!List.of("Paid", "Unpaid").contains(violation.getStatus())) {
            throw new SQLException("Violation status must be Paid or Unpaid.");
        }
        try (Connection connection = databaseManager.getConnection()) {
            syncViolationSequence(connection);
            String sql = "{ call register_violation(?, ?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setInt(1, violation.getVehicleId());
                statement.setDate(2, Date.valueOf(violation.getViolationDate()));
                statement.setString(3, violation.getViolationType());
                statement.setDouble(4, violation.getFineAmount());
                statement.setString(5, violation.getStatus());
                statement.setBoolean(6, false);
                statement.execute();
            }
        }
    }

    private void syncAdminAccessSequence(Connection connection) throws SQLException {
        String sql = """
                select setval(
                    pg_get_serial_sequence('adminaccess', 'access_id'),
                    coalesce((select max(access_id) from adminaccess), 0) + 1,
                    false
                )
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
        }
    }

    private void syncCustomerSequence(Connection connection) throws SQLException {
        String sql = """
                select setval(
                    pg_get_serial_sequence('customer', 'customer_id'),
                    coalesce((select max(customer_id) from customer), 0) + 1,
                    false
                )
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
        }
    }

    private void syncVehicleSequence(Connection connection) throws SQLException {
        String sql = """
                select setval(
                    pg_get_serial_sequence('vehicle', 'vehicle_id'),
                    coalesce((select max(vehicle_id) from vehicle), 0) + 1,
                    false
                )
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
        }
    }

    private void syncCustomerQuerySequence(Connection connection) throws SQLException {
        syncSequence(connection, "customerquery", "query_id");
    }

    private void syncServiceRecordSequence(Connection connection) throws SQLException {
        syncSequence(connection, "servicerecord", "service_id");
    }

    private void syncInsuranceSequence(Connection connection) throws SQLException {
        syncSequence(connection, "insurancerecord", "insurance_id");
    }

    private void syncPoliceReportSequence(Connection connection) throws SQLException {
        syncSequence(connection, "policereport", "report_id");
    }

    private void syncViolationSequence(Connection connection) throws SQLException {
        syncSequence(connection, "violation", "violation_id");
    }

    private void syncSequence(Connection connection, String tableName, String idColumn) throws SQLException {
        String sql = "select setval(pg_get_serial_sequence('" + tableName + "', '" + idColumn + "'), coalesce((select max(" + idColumn + ") from " + tableName + "), 0) + 1, false)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
        }
    }

    private void validateCustomer(Customer customer) throws SQLException {
        requireText(customer.getName(), "Customer name is required.");
        requireText(customer.getAddress(), "Customer address is required.");
        if (!PHONE_PATTERN.matcher(customer.getPhone()).matches()) {
            throw new SQLException("Enter a valid phone number.");
        }
        if (!EMAIL_PATTERN.matcher(customer.getEmail()).matches()) {
            throw new SQLException("Enter a valid email address.");
        }
    }

    private void validateVehicle(Vehicle vehicle) throws SQLException {
        requireText(vehicle.getRegistrationNumber(), "Registration number is required.");
        requireText(vehicle.getMake(), "Vehicle make is required.");
        requireText(vehicle.getModel(), "Vehicle model is required.");
        int maxYear = java.time.Year.now().getValue() + 1;
        if (vehicle.getYear() < 1980 || vehicle.getYear() > maxYear) {
            throw new SQLException("Vehicle year must be between 1980 and " + maxYear + ".");
        }
    }

    private void validateInsuranceRecord(InsuranceRecord record) throws SQLException {
        requireText(record.getProviderName(), "Insurance provider is required.");
        requireText(record.getPolicyNumber(), "Policy number is required.");
        if (!record.getStartDate().isBefore(record.getEndDate())) {
            throw new SQLException("Insurance start date must be before end date.");
        }
        String status = record.getInsuranceStatus();
        if (!List.of("Active", "Expired", "Cancelled").contains(status)) {
            throw new SQLException("Insurance status must be Active, Expired, or Cancelled.");
        }
    }

    private void requireText(String value, String message) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            throw new SQLException(message);
        }
    }

    public void updateAdminAccessRecord(AdminAccessRecord record) throws SQLException {
        try (Connection connection = databaseManager.getConnection()) {
            ensureAdminAccessSchema(connection);
            String sql = "{ call update_user_access(?, ?, ?, ?, ?, ?, ?, ?, ?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setInt(1, record.getAccessId());
                statement.setString(2, record.getUserId());
                statement.setString(3, record.getRoleCode());
                statement.setString(4, record.getUserName());
                statement.setString(5, record.getLoginUsername());
                statement.setString(6, record.getLoginPassword());
                statement.setString(7, record.getOrganization());
                statement.setString(8, record.getAccessLevel());
                statement.setString(9, record.getAccessStatus());
                statement.execute();
            }
        }
    }

    public void deleteAdminAccessRecord(int accessId) throws SQLException {
        try (Connection connection = databaseManager.getConnection()) {
            String sql = "{ call delete_user_access(?) }";
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.setInt(1, accessId);
                statement.execute();
            }
        }
    }

    private List<InsuranceRecord> fetchInsuranceRecords(Connection connection) throws SQLException {
        String sql = "select insurance_id, vehicle_id, provider_name, policy_number, start_date, end_date, insurance_status from insurancerecord order by insurance_id";
        List<InsuranceRecord> records = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                records.add(new InsuranceRecord(
                        resultSet.getInt("insurance_id"),
                        resultSet.getInt("vehicle_id"),
                        resultSet.getString("provider_name"),
                        resultSet.getString("policy_number"),
                        resultSet.getDate("start_date").toLocalDate(),
                        resultSet.getDate("end_date").toLocalDate(),
                        resultSet.getString("insurance_status")
                ));
            }
        }
        return records;
    }

    private List<ServiceRecord> fetchServiceRecords(Connection connection) throws SQLException {
        String sql = "select service_id, vehicle_id, service_date, service_type, description, cost from servicerecord order by service_date desc";
        List<ServiceRecord> records = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                records.add(new ServiceRecord(
                        resultSet.getInt("service_id"),
                        resultSet.getInt("vehicle_id"),
                        resultSet.getDate("service_date").toLocalDate(),
                        resultSet.getString("service_type"),
                        resultSet.getString("description"),
                        resultSet.getDouble("cost")
                ));
            }
        }
        return records;
    }

    private List<Customer> fetchCustomers(Connection connection) throws SQLException {
        String sql = "select customer_id, name, address, phone, email from customer order by customer_id";
        List<Customer> customers = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                customers.add(new Customer(
                        resultSet.getInt("customer_id"),
                        resultSet.getString("name"),
                        resultSet.getString("address"),
                        resultSet.getString("phone"),
                        resultSet.getString("email")
                ));
            }
        }
        return customers;
    }

    private List<CustomerQuery> fetchCustomerQueries(Connection connection) throws SQLException {
        String sql = "select query_id, customer_id, vehicle_id, query_date, query_text, response_text, status from customerquery order by query_date desc";
        List<CustomerQuery> queries = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                queries.add(new CustomerQuery(
                        resultSet.getInt("query_id"),
                        resultSet.getInt("customer_id"),
                        resultSet.getInt("vehicle_id"),
                        resultSet.getDate("query_date").toLocalDate(),
                        resultSet.getString("query_text"),
                        resultSet.getString("response_text"),
                        resultSet.getString("status")
                ));
            }
        }
        return queries;
    }

    private List<PoliceReport> fetchPoliceReports(Connection connection) throws SQLException {
        String sql = "select report_id, vehicle_id, report_date, report_type, description, officer_name from policereport order by report_date desc";
        List<PoliceReport> reports = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                reports.add(new PoliceReport(
                        resultSet.getInt("report_id"),
                        resultSet.getInt("vehicle_id"),
                        resultSet.getDate("report_date").toLocalDate(),
                        resultSet.getString("report_type"),
                        resultSet.getString("description"),
                        resultSet.getString("officer_name")
                ));
            }
        }
        return reports;
    }

    private List<Violation> fetchViolationsFromView(Connection connection) throws SQLException {
        List<Violation> violations = new ArrayList<>();

        String preferredSql = "select violation_id, vehicle_id, violation_date, violation_type, fine_amount, status from vehicle_violation_summary order by violation_date desc";
        String directTableSql = "select violation_id, vehicle_id, violation_date, violation_type, fine_amount, status from violation order by violation_date desc";

        try {
            collectViolations(connection, preferredSql, violations);
        } catch (SQLException exception) {
            collectViolations(connection, directTableSql, violations);
        }

        return violations;
    }

    private void collectViolations(Connection connection, String sql, List<Violation> violations) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                violations.add(new Violation(
                        resultSet.getInt("violation_id"),
                        resultSet.getInt("vehicle_id"),
                        resultSet.getDate("violation_date").toLocalDate(),
                        resultSet.getString("violation_type"),
                        resultSet.getDouble("fine_amount"),
                        resultSet.getString("status")
                ));
            }
        }
    }

    private List<VehicleOwnerView> fetchVehicleOwnerViews(Connection connection) throws SQLException {
        List<VehicleOwnerView> rows = new ArrayList<>();
        String sql = "select registration_number, vehicle_name, owner_name, phone, email, insurance_status from vehicle_owner_overview order by registration_number";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                rows.add(new VehicleOwnerView(
                        resultSet.getString("registration_number"),
                        resultSet.getString("vehicle_name"),
                        resultSet.getString("owner_name"),
                        resultSet.getString("phone"),
                        resultSet.getString("email"),
                        resultSet.getString("insurance_status")
                ));
            }
        }
        return rows;
    }
}
