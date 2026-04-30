package com.example.groupassignment2.controller.portal;

import com.example.groupassignment2.model.Customer;
import com.example.groupassignment2.model.CustomerQuery;
import com.example.groupassignment2.model.ServiceRecord;
import com.example.groupassignment2.model.Vehicle;
import com.example.groupassignment2.service.VehicleSystemService;
import com.example.groupassignment2.util.AlertHelper;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Year;
import java.util.function.Consumer;

public class WorkshopDashboardController {
    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, Number> vehicleIdColumn;
    @FXML private TableColumn<Vehicle, String> registrationColumn;
    @FXML private TableColumn<Vehicle, String> makeColumn;
    @FXML private TableColumn<Vehicle, String> modelColumn;
    @FXML private TableColumn<Vehicle, Number> yearColumn;
    @FXML private TableColumn<Vehicle, Number> ownerIdColumn;
    @FXML private TableView<ServiceRecord> serviceTable;
    @FXML private TableColumn<ServiceRecord, Number> serviceIdColumn;
    @FXML private TableColumn<ServiceRecord, Number> serviceVehicleIdColumn;
    @FXML private TableColumn<ServiceRecord, String> serviceDateColumn;
    @FXML private TableColumn<ServiceRecord, String> serviceTypeColumn;
    @FXML private TableColumn<ServiceRecord, String> serviceDescriptionColumn;
    @FXML private TableColumn<ServiceRecord, Number> serviceCostColumn;
    @FXML private TableView<CustomerQuery> queryTable;
    @FXML private TableColumn<CustomerQuery, Number> queryIdColumn;
    @FXML private TableColumn<CustomerQuery, String> queryCustomerColumn;
    @FXML private TableColumn<CustomerQuery, String> queryVehicleColumn;
    @FXML private TableColumn<CustomerQuery, String> queryDateColumn;
    @FXML private TableColumn<CustomerQuery, String> queryTextColumn;
    @FXML private TableColumn<CustomerQuery, String> queryStatusColumn;

    private ObservableList<Vehicle> vehicleItems;
    private ObservableList<Customer> customerItems;
    private ObservableList<ServiceRecord> serviceItems;
    private ObservableList<CustomerQuery> queryItems;
    private VehicleSystemService vehicleSystemService;
    private boolean databaseConnected;
    private Runnable onDataChanged;
    private Consumer<String> statusCallback;

    @FXML
    public void initialize() {
        vehicleIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getVehicleId()));
        registrationColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRegistrationNumber()));
        makeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMake()));
        modelColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getModel()));
        yearColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getYear()));
        ownerIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getOwnerId()));

        serviceIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getServiceId()));
        serviceVehicleIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getVehicleId()));
        serviceDateColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getServiceDate().toString()));
        serviceTypeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getServiceType()));
        serviceDescriptionColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescription()));
        serviceCostColumn.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getCost()));

        queryIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getQueryId()));
        queryCustomerColumn.setCellValueFactory(cell -> new SimpleStringProperty(resolveCustomerName(cell.getValue().getCustomerId())));
        queryVehicleColumn.setCellValueFactory(cell -> new SimpleStringProperty(resolveVehicleName(cell.getValue().getVehicleId())));
        queryDateColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getQueryDate().toString()));
        queryTextColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getQueryText()));
        queryStatusColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));
    }

    public void configure(
            ObservableList<Vehicle> vehicleItems,
            ObservableList<Customer> customerItems,
            ObservableList<ServiceRecord> serviceItems,
            ObservableList<CustomerQuery> queryItems,
            VehicleSystemService vehicleSystemService,
            boolean databaseConnected,
            Runnable onDataChanged,
            Consumer<String> statusCallback
    ) {
        this.vehicleItems = vehicleItems;
        this.customerItems = customerItems;
        this.serviceItems = serviceItems;
        this.queryItems = queryItems;
        this.vehicleSystemService = vehicleSystemService;
        this.databaseConnected = databaseConnected;
        this.onDataChanged = onDataChanged;
        this.statusCallback = statusCallback;
        vehicleTable.setItems(vehicleItems);
        serviceTable.setItems(serviceItems);
        queryTable.setItems(queryItems);
    }

    @FXML
    private void handleRegisterCustomerVehicle() {
        OptionalCustomerVehicleData formData = showCustomerVehicleDialog();
        if (formData == null) {
            return;
        }

        Customer customer = new Customer(0, formData.customerName(), formData.address(), formData.phone(), formData.email());
        Vehicle vehicle = new Vehicle(0, formData.registration(), formData.make(), formData.model(), formData.year(), 0);
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }

        try {
            vehicleSystemService.createCustomerWithVehicle(customer, vehicle);
            notifyChanged("Customer and first vehicle registered.");
        } catch (SQLException exception) {
            AlertHelper.showError("Registration Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleRegisterExistingCustomerVehicle() {
        if (customerItems == null || customerItems.isEmpty()) {
            notifyChanged("Create a customer with a first vehicle before adding more vehicles.");
            return;
        }

        OptionalExistingVehicleData formData = showExistingCustomerVehicleDialog();
        if (formData == null) {
            return;
        }

        Vehicle vehicle = new Vehicle(0, formData.registration(), formData.make(), formData.model(), formData.year(), formData.ownerId());
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        try {
            vehicleSystemService.createVehicleForExistingCustomer(vehicle);
            notifyChanged("Additional vehicle registered for existing customer.");
        } catch (SQLException exception) {
            AlertHelper.showError("Vehicle Registration Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleAddService() {
        Vehicle selectedVehicle = vehicleTable.getSelectionModel().getSelectedItem();
        if (selectedVehicle == null && !vehicleItems.isEmpty()) {
            selectedVehicle = vehicleItems.get(0);
        }
        if (selectedVehicle == null) {
            notifyChanged("Register a customer with a vehicle first.");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        int nextId = serviceItems.stream().mapToInt(ServiceRecord::getServiceId).max().orElse(1000) + 1;
        ServiceRecord serviceRecord = new ServiceRecord(nextId, selectedVehicle.getVehicleId(), LocalDate.now(), "Routine Service", "Service recorded from workshop portal.", 1450.00);
        try {
            vehicleSystemService.createServiceRecord(serviceRecord);
            notifyChanged("Service record added");
        } catch (SQLException exception) {
            AlertHelper.showError("Service Save Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleEditVehicle() {
        Vehicle selectedVehicle = vehicleTable.getSelectionModel().getSelectedItem();
        if (selectedVehicle == null) {
            notifyChanged("Select a vehicle to edit.");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }

        OptionalExistingVehicleData formData = showEditVehicleDialog(selectedVehicle);
        if (formData == null) {
            return;
        }

        Vehicle updatedVehicle = new Vehicle(
                selectedVehicle.getVehicleId(),
                formData.registration(),
                formData.make(),
                formData.model(),
                formData.year(),
                formData.ownerId()
        );
        try {
            vehicleSystemService.updateVehicle(updatedVehicle);
            notifyChanged("Vehicle details updated.");
        } catch (SQLException exception) {
            AlertHelper.showError("Vehicle Update Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleRespondToQuery() {
        CustomerQuery selected = queryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notifyChanged("Select a customer query to respond to.");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        String response = showQueryResponseDialog(selected);
        if (response == null || response.isBlank()) {
            return;
        }
        try {
            vehicleSystemService.respondCustomerQuery(selected.getQueryId(), response);
            notifyChanged("Customer query answered.");
        } catch (SQLException exception) {
            AlertHelper.showError("Query Response Failed", exception.getMessage());
        }
    }

    private String showQueryResponseDialog(CustomerQuery query) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Respond To Customer Query");
        ButtonType saveButtonType = new ButtonType("Send Response", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
        TextArea responseArea = new TextArea();
        responseArea.setWrapText(true);
        responseArea.setPrefRowCount(6);
        responseArea.setPromptText("Response for: " + query.getQueryText());
        dialog.getDialogPane().setContent(responseArea);
        dialog.setResultConverter(button -> button == saveButtonType ? safe(responseArea.getText()) : null);
        return dialog.showAndWait().orElse(null);
    }

    private OptionalCustomerVehicleData showCustomerVehicleDialog() {
        Dialog<OptionalCustomerVehicleData> dialog = new Dialog<>();
        dialog.setTitle("Register Customer With First Vehicle");
        ButtonType saveButtonType = new ButtonType("Save Customer And Vehicle", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        TextField customerNameField = new TextField();
        TextField addressField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();
        TextField registrationField = new TextField();
        TextField makeField = new TextField();
        TextField modelField = new TextField();
        TextField yearField = new TextField();

        grid.add(new Label("Customer Name"), 0, 0);
        grid.add(customerNameField, 1, 0);
        grid.add(new Label("Address"), 0, 1);
        grid.add(addressField, 1, 1);
        grid.add(new Label("Phone"), 0, 2);
        grid.add(phoneField, 1, 2);
        grid.add(new Label("Email"), 0, 3);
        grid.add(emailField, 1, 3);
        grid.add(new Label("Registration"), 0, 4);
        grid.add(registrationField, 1, 4);
        grid.add(new Label("Make"), 0, 5);
        grid.add(makeField, 1, 5);
        grid.add(new Label("Model"), 0, 6);
        grid.add(modelField, 1, 6);
        grid.add(new Label("Year"), 0, 7);
        grid.add(yearField, 1, 7);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(button -> {
            if (button != saveButtonType) {
                return null;
            }
            String customerName = safe(customerNameField.getText());
            String address = safe(addressField.getText());
            String phone = safe(phoneField.getText());
            String email = safe(emailField.getText());
            String registration = safe(registrationField.getText()).toUpperCase();
            String make = safe(makeField.getText());
            String model = safe(modelField.getText());
            String yearText = safe(yearField.getText());

            if (customerName.isBlank() || address.isBlank() || phone.isBlank() || email.isBlank() || registration.isBlank() || make.isBlank() || model.isBlank() || yearText.isBlank()) {
                AlertHelper.showError("Missing Details", "Customer and vehicle details are all required.");
                return null;
            }
            int year = parseYear(yearText);
            if (year < 1980 || year > Year.now().getValue() + 1) {
                AlertHelper.showError("Invalid Year", "Enter a valid vehicle year.");
                return null;
            }
            return new OptionalCustomerVehicleData(customerName, address, phone, email, registration, make, model, year);
        });

        return dialog.showAndWait().orElse(null);
    }

    private OptionalExistingVehicleData showExistingCustomerVehicleDialog() {
        Dialog<OptionalExistingVehicleData> dialog = new Dialog<>();
        dialog.setTitle("Register Vehicle For Existing Customer");
        ButtonType saveButtonType = new ButtonType("Save Vehicle", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        ComboBox<Customer> customerComboBox = new ComboBox<>();
        customerComboBox.setItems(customerItems);
        customerComboBox.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getCustomerId() + " - " + item.getName());
            }
        });
        customerComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getCustomerId() + " - " + item.getName());
            }
        });
        customerComboBox.getSelectionModel().selectFirst();

        TextField registrationField = new TextField();
        TextField makeField = new TextField();
        TextField modelField = new TextField();
        TextField yearField = new TextField();

        grid.add(new Label("Customer"), 0, 0);
        grid.add(customerComboBox, 1, 0);
        grid.add(new Label("Registration"), 0, 1);
        grid.add(registrationField, 1, 1);
        grid.add(new Label("Make"), 0, 2);
        grid.add(makeField, 1, 2);
        grid.add(new Label("Model"), 0, 3);
        grid.add(modelField, 1, 3);
        grid.add(new Label("Year"), 0, 4);
        grid.add(yearField, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(button -> {
            if (button != saveButtonType) {
                return null;
            }
            Customer customer = customerComboBox.getSelectionModel().getSelectedItem();
            String registration = safe(registrationField.getText()).toUpperCase();
            String make = safe(makeField.getText());
            String model = safe(modelField.getText());
            String yearText = safe(yearField.getText());
            if (customer == null || registration.isBlank() || make.isBlank() || model.isBlank() || yearText.isBlank()) {
                AlertHelper.showError("Missing Details", "Select a customer and complete all vehicle details.");
                return null;
            }
            int year = parseYear(yearText);
            if (year < 1980 || year > Year.now().getValue() + 1) {
                AlertHelper.showError("Invalid Year", "Enter a valid vehicle year.");
                return null;
            }
            return new OptionalExistingVehicleData(customer.getCustomerId(), registration, make, model, year);
        });

        return dialog.showAndWait().orElse(null);
    }

    private OptionalExistingVehicleData showEditVehicleDialog(Vehicle vehicle) {
        Dialog<OptionalExistingVehicleData> dialog = new Dialog<>();
        dialog.setTitle("Edit Vehicle Details");
        ButtonType saveButtonType = new ButtonType("Save Vehicle Changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);

        ComboBox<Customer> customerComboBox = new ComboBox<>();
        customerComboBox.setItems(customerItems);
        customerComboBox.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getCustomerId() + " - " + item.getName());
            }
        });
        customerComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getCustomerId() + " - " + item.getName());
            }
        });
        customerItems.stream()
                .filter(customer -> customer.getCustomerId() == vehicle.getOwnerId())
                .findFirst()
                .ifPresent(customer -> customerComboBox.getSelectionModel().select(customer));

        TextField registrationField = new TextField(vehicle.getRegistrationNumber());
        TextField makeField = new TextField(vehicle.getMake());
        TextField modelField = new TextField(vehicle.getModel());
        TextField yearField = new TextField(String.valueOf(vehicle.getYear()));

        grid.add(new Label("Customer"), 0, 0);
        grid.add(customerComboBox, 1, 0);
        grid.add(new Label("Registration"), 0, 1);
        grid.add(registrationField, 1, 1);
        grid.add(new Label("Make"), 0, 2);
        grid.add(makeField, 1, 2);
        grid.add(new Label("Model"), 0, 3);
        grid.add(modelField, 1, 3);
        grid.add(new Label("Year"), 0, 4);
        grid.add(yearField, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(button -> {
            if (button != saveButtonType) {
                return null;
            }
            Customer customer = customerComboBox.getSelectionModel().getSelectedItem();
            String registration = safe(registrationField.getText()).toUpperCase();
            String make = safe(makeField.getText());
            String model = safe(modelField.getText());
            String yearText = safe(yearField.getText());
            if (customer == null || registration.isBlank() || make.isBlank() || model.isBlank() || yearText.isBlank()) {
                AlertHelper.showError("Missing Details", "Select a customer and complete all vehicle details.");
                return null;
            }
            int year = parseYear(yearText);
            if (year < 1980 || year > Year.now().getValue() + 1) {
                AlertHelper.showError("Invalid Year", "Enter a valid vehicle year.");
                return null;
            }
            return new OptionalExistingVehicleData(customer.getCustomerId(), registration, make, model, year);
        });

        return dialog.showAndWait().orElse(null);
    }

    private int parseYear(String yearText) {
        try {
            return Integer.parseInt(yearText);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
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

    private record OptionalCustomerVehicleData(
            String customerName,
            String address,
            String phone,
            String email,
            String registration,
            String make,
            String model,
            int year
    ) {
    }

    private record OptionalExistingVehicleData(
            int ownerId,
            String registration,
            String make,
            String model,
            int year
    ) {
    }
}
