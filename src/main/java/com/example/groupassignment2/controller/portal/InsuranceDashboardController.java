package com.example.groupassignment2.controller.portal;

import com.example.groupassignment2.model.Customer;
import com.example.groupassignment2.model.InsuranceClaim;
import com.example.groupassignment2.model.InsuranceRecord;
import com.example.groupassignment2.model.Vehicle;
import com.example.groupassignment2.model.VehicleOwnerView;
import com.example.groupassignment2.service.VehicleSystemService;
import com.example.groupassignment2.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.function.Consumer;

public class InsuranceDashboardController {
    @FXML private TableView<InsuranceRecord> insuranceTable;
    @FXML private TableColumn<InsuranceRecord, Number> insuranceIdColumn;
    @FXML private TableColumn<InsuranceRecord, Number> insuranceVehicleIdColumn;
    @FXML private TableColumn<InsuranceRecord, String> insuranceProviderColumn;
    @FXML private TableColumn<InsuranceRecord, String> policyNumberColumn;
    @FXML private TableColumn<InsuranceRecord, String> insuranceStartColumn;
    @FXML private TableColumn<InsuranceRecord, String> insuranceEndColumn;
    @FXML private TableColumn<InsuranceRecord, String> insuranceStatusColumn;
    @FXML private TableView<InsuranceClaim> claimTable;
    @FXML private TableColumn<InsuranceClaim, Number> claimIdColumn;
    @FXML private TableColumn<InsuranceClaim, String> claimCustomerColumn;
    @FXML private TableColumn<InsuranceClaim, String> claimVehicleColumn;
    @FXML private TableColumn<InsuranceClaim, String> claimDateColumn;
    @FXML private TableColumn<InsuranceClaim, String> claimTypeColumn;
    @FXML private TableColumn<InsuranceClaim, String> claimDescriptionColumn;
    @FXML private TableColumn<InsuranceClaim, String> claimStatusColumn;
    @FXML private TableView<VehicleOwnerView> ownershipViewTable;
    @FXML private TableColumn<VehicleOwnerView, String> ownerViewRegistrationColumn;
    @FXML private TableColumn<VehicleOwnerView, String> ownerViewVehicleColumn;
    @FXML private TableColumn<VehicleOwnerView, String> ownerViewNameColumn;
    @FXML private TableColumn<VehicleOwnerView, String> ownerViewPhoneColumn;
    @FXML private TableColumn<VehicleOwnerView, String> ownerViewEmailColumn;
    @FXML private TableColumn<VehicleOwnerView, String> ownerViewInsuranceColumn;

    private ObservableList<InsuranceRecord> insuranceItems;
    private ObservableList<InsuranceClaim> claimItems;
    private ObservableList<VehicleOwnerView> ownershipItems;
    private ObservableList<Vehicle> vehicleItems;
    private ObservableList<Customer> customerItems;
    private VehicleSystemService vehicleSystemService;
    private boolean databaseConnected;
    private Runnable onDataChanged;
    private Consumer<String> statusCallback;

    @FXML
    public void initialize() {
        insuranceIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getInsuranceId()));
        insuranceVehicleIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getVehicleId()));
        insuranceProviderColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getProviderName()));
        policyNumberColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPolicyNumber()));
        insuranceStartColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStartDate().toString()));
        insuranceEndColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEndDate().toString()));
        insuranceStatusColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getInsuranceStatus()));

        claimIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getClaimId()));
        claimCustomerColumn.setCellValueFactory(cell -> new SimpleStringProperty(resolveCustomerName(cell.getValue().getCustomerId())));
        claimVehicleColumn.setCellValueFactory(cell -> new SimpleStringProperty(resolveVehicleName(cell.getValue().getVehicleId())));
        claimDateColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getReportDate().toString()));
        claimTypeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getProblemType()));
        claimDescriptionColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescription()));
        claimStatusColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));

        ownerViewRegistrationColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRegistrationNumber()));
        ownerViewVehicleColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getVehicleName()));
        ownerViewNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOwnerName()));
        ownerViewPhoneColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPhone()));
        ownerViewEmailColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        ownerViewInsuranceColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getInsuranceStatus()));
    }

    public void configure(
            ObservableList<InsuranceRecord> insuranceItems,
            ObservableList<InsuranceClaim> claimItems,
            ObservableList<VehicleOwnerView> ownershipItems,
            ObservableList<Vehicle> vehicleItems,
            ObservableList<Customer> customerItems,
            VehicleSystemService vehicleSystemService,
            boolean databaseConnected,
            Runnable onDataChanged,
            Consumer<String> statusCallback
    ) {
        this.insuranceItems = insuranceItems;
        this.claimItems = claimItems;
        this.ownershipItems = ownershipItems;
        this.vehicleItems = vehicleItems;
        this.customerItems = customerItems;
        this.vehicleSystemService = vehicleSystemService;
        this.databaseConnected = databaseConnected;
        this.onDataChanged = onDataChanged;
        this.statusCallback = statusCallback;
        insuranceTable.setItems(insuranceItems);
        claimTable.setItems(claimItems);
        ownershipViewTable.setItems(ownershipItems);
    }

    @FXML
    private void handleAddInsurance() {
        Vehicle selectedVehicle = resolveSelectedVehicle();
        if (selectedVehicle == null) {
            notifyChanged("Select a customer vehicle to add under cover");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        int nextId = insuranceItems.stream().mapToInt(InsuranceRecord::getInsuranceId).max().orElse(900) + 1;
        InsuranceRecord record = new InsuranceRecord(
                nextId,
                selectedVehicle.getVehicleId(),
                "Basotho Cover",
                "POL-" + nextId,
                LocalDate.now(),
                LocalDate.now().plusYears(1),
                "Active"
        );
        try {
            vehicleSystemService.createInsuranceRecord(record);
            notifyChanged("Customer vehicle added under active insurance cover");
        } catch (SQLException exception) {
            AlertHelper.showError("Insurance Save Failed", exception.getMessage());
        }
    }

    private Vehicle resolveSelectedVehicle() {
        VehicleOwnerView selectedOwnerView = ownershipViewTable.getSelectionModel().getSelectedItem();
        if (selectedOwnerView != null) {
            return vehicleItems.stream()
                    .filter(vehicle -> vehicle.getRegistrationNumber().equalsIgnoreCase(selectedOwnerView.getRegistrationNumber()))
                    .findFirst()
                    .orElse(null);
        }
        InsuranceRecord selectedInsurance = insuranceTable.getSelectionModel().getSelectedItem();
        if (selectedInsurance != null) {
            return vehicleItems.stream()
                    .filter(vehicle -> vehicle.getVehicleId() == selectedInsurance.getVehicleId())
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    @FXML
    private void handleUpdateInsurance() {
        InsuranceRecord selected = insuranceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notifyChanged("Select an insurance record to update");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        InsuranceRecord updated = new InsuranceRecord(
                selected.getInsuranceId(),
                selected.getVehicleId(),
                selected.getProviderName(),
                selected.getPolicyNumber(),
                selected.getStartDate(),
                selected.getEndDate().plusMonths(6),
                "Active"
        );
        try {
            vehicleSystemService.updateInsuranceRecord(updated);
            notifyChanged("Insurance record updated in PostgreSQL");
        } catch (SQLException exception) {
            AlertHelper.showError("Insurance Update Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleReviewClaim() {
        updateSelectedClaim("Under Review");
    }

    @FXML
    private void handleCloseClaim() {
        updateSelectedClaim("Closed");
    }

    private void updateSelectedClaim(String status) {
        InsuranceClaim selected = claimTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notifyChanged("Select a customer problem report first.");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        try {
            vehicleSystemService.updateInsuranceClaimStatus(selected.getClaimId(), status);
            notifyChanged("Insurance claim marked as " + status + ".");
        } catch (SQLException exception) {
            AlertHelper.showError("Claim Update Failed", exception.getMessage());
        }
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

    private String resolveCustomerName(int customerId) {
        if (customerItems == null) {
            return "Customer " + customerId;
        }
        return customerItems.stream()
                .filter(customer -> customer.getCustomerId() == customerId)
                .map(Customer::getName)
                .findFirst()
                .orElse("Customer " + customerId);
    }

    private String resolveVehicleName(int vehicleId) {
        if (vehicleItems == null) {
            return "Vehicle " + vehicleId;
        }
        return vehicleItems.stream()
                .filter(vehicle -> vehicle.getVehicleId() == vehicleId)
                .map(vehicle -> vehicle.getRegistrationNumber() + " - " + vehicle.getDisplayName())
                .findFirst()
                .orElse("Vehicle " + vehicleId);
    }
}
