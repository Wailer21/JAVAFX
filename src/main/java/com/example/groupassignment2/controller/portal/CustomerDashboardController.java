package com.example.groupassignment2.controller.portal;

import com.example.groupassignment2.model.Customer;
import com.example.groupassignment2.model.CustomerQuery;
import com.example.groupassignment2.model.Vehicle;
import com.example.groupassignment2.service.VehicleSystemService;
import com.example.groupassignment2.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.function.Consumer;

public class CustomerDashboardController {
    @FXML private Label customerOwnedCountLabel;
    @FXML private Label customerQueryCountLabel;
    @FXML private Label customerResponseCountLabel;
    @FXML private TableView<Customer> customerDetailsTable;
    @FXML private TableColumn<Customer, String> customerNameColumn;
    @FXML private TableColumn<Customer, String> customerAddressColumn;
    @FXML private TableColumn<Customer, String> customerPhoneColumn;
    @FXML private TableColumn<Customer, String> customerEmailColumn;
    @FXML private TableView<Vehicle> customerVehicleTable;
    @FXML private TableColumn<Vehicle, String> customerVehicleRegistrationColumn;
    @FXML private TableColumn<Vehicle, String> customerVehicleMakeColumn;
    @FXML private TableColumn<Vehicle, String> customerVehicleModelColumn;
    @FXML private TableColumn<Vehicle, Number> customerVehicleYearColumn;
    @FXML private TextArea customerQueryInputArea;
    @FXML private ComboBox<String> problemTypeComboBox;
    @FXML private TextArea problemDescriptionArea;
    @FXML private TableView<CustomerQuery> customerResponseTable;
    @FXML private TableColumn<CustomerQuery, String> customerResponseDateColumn;
    @FXML private TableColumn<CustomerQuery, String> customerResponseQueryColumn;
    @FXML private TableColumn<CustomerQuery, String> customerResponseTextColumn;
    @FXML private TableColumn<CustomerQuery, String> customerResponseStatusColumn;

    private ObservableList<Vehicle> customerVehicles;
    private ObservableList<Customer> customerDetails;
    private ObservableList<CustomerQuery> customerQueries;
    private ObservableList<CustomerQuery> masterQueries;
    private Integer currentCustomerId;
    private VehicleSystemService vehicleSystemService;
    private boolean databaseConnected;
    private Runnable onDataChanged;
    private Consumer<String> statusCallback;

    @FXML
    public void initialize() {
        customerNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        customerAddressColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAddress()));
        customerPhoneColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPhone()));
        customerEmailColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));

        customerVehicleRegistrationColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRegistrationNumber()));
        customerVehicleMakeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMake()));
        customerVehicleModelColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getModel()));
        customerVehicleYearColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getYear()));

        customerResponseDateColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getQueryDate().toString()));
        customerResponseQueryColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getQueryText()));
        customerResponseTextColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getResponseText()));
        customerResponseStatusColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));
        problemTypeComboBox.setItems(FXCollections.observableArrayList("Accident", "Mechanical", "Theft", "Damage", "Other"));
        problemTypeComboBox.getSelectionModel().select("Mechanical");
    }

    public void configure(
            ObservableList<Customer> customerDetails,
            ObservableList<Vehicle> customerVehicles,
            ObservableList<CustomerQuery> customerQueries,
            ObservableList<CustomerQuery> masterQueries,
            Integer currentCustomerId,
            VehicleSystemService vehicleSystemService,
            boolean databaseConnected,
            Runnable onDataChanged,
            Consumer<String> statusCallback
    ) {
        this.customerDetails = customerDetails;
        this.customerVehicles = customerVehicles;
        this.customerQueries = customerQueries;
        this.masterQueries = masterQueries;
        this.currentCustomerId = currentCustomerId;
        this.vehicleSystemService = vehicleSystemService;
        this.databaseConnected = databaseConnected;
        this.onDataChanged = onDataChanged;
        this.statusCallback = statusCallback;
        customerDetailsTable.setItems(customerDetails);
        customerVehicleTable.setItems(customerVehicles);
        customerResponseTable.setItems(customerQueries);
        refreshCounts();
    }

    @FXML
    private void handleSubmitQuery() {
        String text = customerQueryInputArea.getText() == null ? "" : customerQueryInputArea.getText().trim();
        if (text.isBlank() || currentCustomerId == null || customerVehicles.isEmpty()) {
            notifyChanged("Enter a query and make sure a vehicle exists");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        int nextId = masterQueries.stream().mapToInt(CustomerQuery::getQueryId).max().orElse(500) + 1;
        CustomerQuery query = new CustomerQuery(
                nextId,
                currentCustomerId,
                customerVehicles.get(0).getVehicleId(),
                LocalDate.now(),
                text,
                "",
                "Pending"
        );
        try {
            vehicleSystemService.createCustomerQuery(query);
            customerQueryInputArea.clear();
            notifyChanged("Customer query submitted to PostgreSQL");
        } catch (SQLException exception) {
            AlertHelper.showError("Query Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleReportProblem() {
        Vehicle selectedVehicle = customerVehicleTable.getSelectionModel().getSelectedItem();
        if (selectedVehicle == null && customerVehicles != null && !customerVehicles.isEmpty()) {
            selectedVehicle = customerVehicles.get(0);
        }
        String problemType = problemTypeComboBox.getSelectionModel().getSelectedItem();
        String description = problemDescriptionArea.getText() == null ? "" : problemDescriptionArea.getText().trim();
        if (currentCustomerId == null || selectedVehicle == null) {
            notifyChanged("Select a vehicle before reporting a problem.");
            return;
        }
        if (description.isBlank()) {
            notifyChanged("State the problem before submitting the report.");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        try {
            vehicleSystemService.reportCustomerProblem(currentCustomerId, selectedVehicle.getVehicleId(), problemType, description);
            problemDescriptionArea.clear();
            notifyChanged("The problem was sent to insurance" + ("Theft".equalsIgnoreCase(problemType) ? " and a police theft case was opened." : "."));
        } catch (SQLException exception) {
            AlertHelper.showError("Problem Report Failed", exception.getMessage());
        }
    }

    private void refreshCounts() {
        customerOwnedCountLabel.setText(String.valueOf(customerVehicles == null ? 0 : customerVehicles.size()));
        customerQueryCountLabel.setText(String.valueOf(customerQueries == null ? 0 : customerQueries.size()));
        long responses = customerQueries == null ? 0 : customerQueries.stream().filter(query -> query.getResponseText() != null && !query.getResponseText().isBlank()).count();
        customerResponseCountLabel.setText(String.valueOf(responses));
    }

    private void notifyChanged(String message) {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
        if (statusCallback != null) {
            statusCallback.accept(message);
        }
    }

    private void showDatabaseRequired() {
        AlertHelper.showError("Database Required", "Connect to PostgreSQL before changing system records.");
    }
}
