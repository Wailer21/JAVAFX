package com.example.groupassignment2.controller.portal;

import com.example.groupassignment2.model.PoliceReport;
import com.example.groupassignment2.model.Vehicle;
import com.example.groupassignment2.model.VehicleOwnerView;
import com.example.groupassignment2.model.Violation;
import com.example.groupassignment2.service.VehicleSystemService;
import com.example.groupassignment2.util.AlertHelper;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.function.Consumer;

public class PoliceDashboardController {
    @FXML private TextField policeSearchField;
    @FXML private TableView<VehicleOwnerView> policeVehicleTable;
    @FXML private TableColumn<VehicleOwnerView, String> policeRegistrationColumn;
    @FXML private TableColumn<VehicleOwnerView, String> policeVehicleColumn;
    @FXML private TableColumn<VehicleOwnerView, String> policeOwnerColumn;
    @FXML private TableColumn<VehicleOwnerView, String> policePhoneColumn;
    @FXML private TableColumn<VehicleOwnerView, String> policeEmailColumn;
    @FXML private TableColumn<VehicleOwnerView, String> policeInsuranceColumn;
    @FXML private TableView<PoliceReport> reportTable;
    @FXML private TableColumn<PoliceReport, Number> reportIdColumn;
    @FXML private TableColumn<PoliceReport, Number> reportVehicleIdColumn;
    @FXML private TableColumn<PoliceReport, String> reportDateColumn;
    @FXML private TableColumn<PoliceReport, String> reportTypeColumn;
    @FXML private TableColumn<PoliceReport, String> reportDescriptionColumn;
    @FXML private TableColumn<PoliceReport, String> officerNameColumn;
    @FXML private TableView<Violation> violationTable;
    @FXML private TableColumn<Violation, Number> violationIdColumn;
    @FXML private TableColumn<Violation, Number> violationVehicleIdColumn;
    @FXML private TableColumn<Violation, String> violationDateColumn;
    @FXML private TableColumn<Violation, String> violationTypeColumn;
    @FXML private TableColumn<Violation, Number> fineAmountColumn;
    @FXML private TableColumn<Violation, String> violationStatusColumn;

    private ObservableList<VehicleOwnerView> policeVehicleItems;
    private ObservableList<PoliceReport> reportItems;
    private ObservableList<Violation> violationItems;
    private ObservableList<Vehicle> vehicleItems;
    private FilteredList<VehicleOwnerView> filteredVehicles;
    private VehicleSystemService vehicleSystemService;
    private boolean databaseConnected;
    private Runnable onDataChanged;
    private Consumer<String> statusCallback;
    private String officerName = "Police Officer";

    @FXML
    public void initialize() {
        policeRegistrationColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRegistrationNumber()));
        policeVehicleColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getVehicleName()));
        policeOwnerColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOwnerName()));
        policePhoneColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPhone()));
        policeEmailColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        policeInsuranceColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getInsuranceStatus()));

        reportIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getReportId()));
        reportVehicleIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getVehicleId()));
        reportDateColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getReportDate().toString()));
        reportTypeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getReportType()));
        reportDescriptionColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescription()));
        officerNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOfficerName()));

        violationIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getViolationId()));
        violationVehicleIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getVehicleId()));
        violationDateColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getViolationDate().toString()));
        violationTypeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getViolationType()));
        fineAmountColumn.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getFineAmount()));
        violationStatusColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));
        policeSearchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilter(newValue));
    }

    public void configure(
            ObservableList<VehicleOwnerView> policeVehicleItems,
            ObservableList<PoliceReport> reportItems,
            ObservableList<Violation> violationItems,
            ObservableList<Vehicle> vehicleItems,
            String officerName,
            VehicleSystemService vehicleSystemService,
            boolean databaseConnected,
            Runnable onDataChanged,
            Consumer<String> statusCallback
    ) {
        this.policeVehicleItems = policeVehicleItems;
        this.reportItems = reportItems;
        this.violationItems = violationItems;
        this.vehicleItems = vehicleItems;
        this.officerName = officerName;
        this.vehicleSystemService = vehicleSystemService;
        this.databaseConnected = databaseConnected;
        this.onDataChanged = onDataChanged;
        this.statusCallback = statusCallback;
        this.filteredVehicles = new FilteredList<>(policeVehicleItems, item -> true);
        policeVehicleTable.setItems(filteredVehicles);
        reportTable.setItems(reportItems);
        violationTable.setItems(violationItems);
        applyFilter(policeSearchField.getText());
    }

    @FXML
    private void handleAddViolation() {
        Integer vehicleId = resolveSelectedVehicleId();
        if (vehicleId == null) {
            notifyChanged("Select a vehicle first");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        int nextId = violationItems.stream().mapToInt(Violation::getViolationId).max().orElse(800) + 1;
        Violation violation = new Violation(nextId, vehicleId, LocalDate.now(), "Checkpoint Violation", 650.00, "Unpaid");
        try {
            vehicleSystemService.createViolation(violation);
            notifyChanged("Violation recorded in PostgreSQL");
        } catch (SQLException exception) {
            AlertHelper.showError("Violation Save Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleAddReport() {
        Integer vehicleId = resolveSelectedVehicleId();
        if (vehicleId == null) {
            notifyChanged("Select a vehicle first");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        int nextId = reportItems.stream().mapToInt(PoliceReport::getReportId).max().orElse(700) + 1;
        PoliceReport report = new PoliceReport(nextId, vehicleId, LocalDate.now(), "Theft Alert", "Report captured from police portal.", officerName);
        try {
            vehicleSystemService.createPoliceReport(report);
            notifyChanged("Police report added to PostgreSQL");
        } catch (SQLException exception) {
            AlertHelper.showError("Police Report Save Failed", exception.getMessage());
        }
    }

    private void applyFilter(String value) {
        if (filteredVehicles == null) {
            return;
        }
        String filter = value == null ? "" : value.trim().toLowerCase();
        filteredVehicles.setPredicate(item ->
                filter.isBlank()
                        || item.getRegistrationNumber().toLowerCase().contains(filter)
                        || item.getVehicleName().toLowerCase().contains(filter)
                        || item.getOwnerName().toLowerCase().contains(filter)
                        || item.getPhone().toLowerCase().contains(filter)
                        || item.getEmail().toLowerCase().contains(filter));
    }

    private Integer resolveSelectedVehicleId() {
        VehicleOwnerView selected = policeVehicleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return null;
        }
        return vehicleItems.stream()
                .filter(vehicle -> vehicle.getRegistrationNumber().equalsIgnoreCase(selected.getRegistrationNumber()))
                .map(Vehicle::getVehicleId)
                .findFirst()
                .orElse(null);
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
