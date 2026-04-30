package com.example.groupassignment2.controller.portal;

import com.example.groupassignment2.model.AccessProfile;
import com.example.groupassignment2.model.AdminAccessRecord;
import com.example.groupassignment2.service.VehicleSystemService;
import com.example.groupassignment2.util.AlertHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

public class AdminDashboardController {
    @FXML private TableView<AdminAccessRecord> adminTable;
    @FXML private TableColumn<AdminAccessRecord, Number> adminAccessIdColumn;
    @FXML private TableColumn<AdminAccessRecord, String> adminUserIdColumn;
    @FXML private TableColumn<AdminAccessRecord, String> adminRoleColumn;
    @FXML private TableColumn<AdminAccessRecord, String> adminUserNameColumn;
    @FXML private TableColumn<AdminAccessRecord, String> adminUsernameColumn;
    @FXML private TableColumn<AdminAccessRecord, String> adminOrganizationColumn;
    @FXML private TableColumn<AdminAccessRecord, String> adminAccessLevelColumn;
    @FXML private TableColumn<AdminAccessRecord, String> adminStatusColumn;

    private ObservableList<AdminAccessRecord> adminItems;
    private List<AccessProfile> profiles;
    private VehicleSystemService vehicleSystemService;
    private boolean databaseConnected;
    private Runnable onDataChanged;
    private Consumer<String> statusCallback;

    @FXML
    public void initialize() {
        adminAccessIdColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getAccessId()));
        adminUserIdColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUserId()));
        adminRoleColumn.setCellValueFactory(cell -> new SimpleStringProperty(resolveRoleName(cell.getValue().getRoleCode())));
        adminUserNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUserName()));
        adminUsernameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLoginUsername()));
        adminOrganizationColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getOrganization()));
        adminAccessLevelColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAccessLevel()));
        adminStatusColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAccessStatus()));
    }

    public void configure(
            ObservableList<AdminAccessRecord> adminItems,
            List<AccessProfile> profiles,
            VehicleSystemService vehicleSystemService,
            boolean databaseConnected,
            Runnable onDataChanged,
            Consumer<String> statusCallback
    ) {
        this.adminItems = adminItems;
        this.profiles = profiles;
        this.vehicleSystemService = vehicleSystemService;
        this.databaseConnected = databaseConnected;
        this.onDataChanged = onDataChanged;
        this.statusCallback = statusCallback;
        adminTable.setItems(adminItems);
    }

    @FXML
    private void handleAddUser() {
        Optional<AccountFormResult> formResult = showAccountDialog("Create Person Account", null);
        if (formResult.isEmpty()) {
            return;
        }

        AccountFormResult result = formResult.get();
        AccessProfile profile = result.profile();
        PersonFormController.AccountFormData formData = result.formData();
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }
        AdminAccessRecord draftRecord = new AdminAccessRecord(
                nextAccessId(),
                generateUserId(profile),
                profile.getUserIdPrefix(),
                formData.fullName(),
                formData.username(),
                formData.password(),
                buildOrganizationValue(formData),
                resolveAccessLevel(profile),
                "Active"
        );

        try {
            vehicleSystemService.createAdminAccessRecord(draftRecord);
            notifyChanged("User account created in PostgreSQL.");
        } catch (SQLException exception) {
            AlertHelper.showError("Create User Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleEditUser() {
        AdminAccessRecord selected = adminTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notifyStatus("Select a user to edit.");
            return;
        }

        AccessProfile profile = profileForRole(selected.getRoleCode());
        if (profile == null) {
            notifyStatus("The selected account has no valid role mapping.");
            return;
        }

        Optional<AccountFormResult> formResult = showAccountDialog("Edit " + profile.getProfileName() + " Account", selected);
        if (formResult.isEmpty()) {
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }

        PersonFormController.AccountFormData formData = formResult.get().formData();
        AdminAccessRecord updatedRecord = new AdminAccessRecord(
                selected.getAccessId(),
                selected.getUserId(),
                profile.getUserIdPrefix(),
                formData.fullName(),
                formData.username(),
                formData.password(),
                buildOrganizationValue(formData),
                resolveAccessLevel(profile),
                selected.getAccessStatus()
        );

        try {
            vehicleSystemService.updateAdminAccessRecord(updatedRecord);
            notifyChanged("User account updated in PostgreSQL.");
        } catch (SQLException exception) {
            AlertHelper.showError("Update User Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleDeleteUser() {
        AdminAccessRecord selected = adminTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notifyStatus("Select a user to delete.");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }

        try {
            vehicleSystemService.deleteAdminAccessRecord(selected.getAccessId());
            notifyChanged("User account deleted from PostgreSQL.");
        } catch (SQLException exception) {
            AlertHelper.showError("Delete User Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleToggleAccess() {
        AdminAccessRecord selected = adminTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notifyStatus("Select a user to change access.");
            return;
        }
        if (!databaseConnected) {
            showDatabaseRequired();
            return;
        }

        AdminAccessRecord updatedRecord = new AdminAccessRecord(
                selected.getAccessId(),
                selected.getUserId(),
                selected.getRoleCode(),
                selected.getUserName(),
                selected.getLoginUsername(),
                selected.getLoginPassword(),
                selected.getOrganization(),
                selected.getAccessLevel(),
                selected.isActive() ? "Disabled" : "Active"
        );

        try {
            vehicleSystemService.updateAdminAccessRecord(updatedRecord);
            notifyChanged("User access updated in PostgreSQL.");
        } catch (SQLException exception) {
            AlertHelper.showError("Access Update Failed", exception.getMessage());
        }
    }

    private Optional<AccountFormResult> showAccountDialog(String title, AdminAccessRecord existingRecord) {
        Dialog<AccountFormResult> dialog = new Dialog<>();
        dialog.setTitle(title);

        ButtonType saveButtonType = new ButtonType(existingRecord == null ? "Create Account" : "Save Changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        PersonFormController formController = loadPersonForm(dialog, existingRecord);
        dialog.setResultConverter(button -> {
            if (button != saveButtonType) {
                return null;
            }
            String validationMessage = formController.validationMessage();
            if (!validationMessage.isBlank()) {
                AlertHelper.showError("Invalid Account Details", validationMessage);
                return null;
            }
            return new AccountFormResult(formController.selectedProfile(), formController.getFormData());
        });

        return dialog.showAndWait();
    }

    private PersonFormController loadPersonForm(Dialog<AccountFormResult> dialog, AdminAccessRecord existingRecord) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/groupassignment2/form.fxml"));
            Node form = loader.load();
            PersonFormController controller = loader.getController();
            controller.configure(profiles, this::generateUserId, existingRecord);
            dialog.getDialogPane().setContent(form);
            return controller;
        } catch (IOException exception) {
            throw new RuntimeException("Failed to load person form", exception);
        }
    }

    private AccessProfile profileForRole(String roleCode) {
        if (roleCode == null) {
            return null;
        }
        return profiles.stream()
                .filter(profile -> roleCode.toUpperCase(Locale.ROOT).startsWith(profile.getUserIdPrefix()))
                .findFirst()
                .orElse(null);
    }

    private String resolveRoleName(String roleCode) {
        AccessProfile profile = profileForRole(roleCode);
        return profile == null ? roleCode : profile.getProfileName();
    }

    private String resolveAccessLevel(AccessProfile profile) {
        return profile.getProfileName() + " Access";
    }

    private int nextAccessId() {
        return adminItems.stream().mapToInt(AdminAccessRecord::getAccessId).max().orElse(0) + 1;
    }

    private String generateUserId(AccessProfile profile) {
        int nextSuffix = adminItems.stream()
                .filter(record -> profile.getUserIdPrefix().equalsIgnoreCase(record.getRoleCode()))
                .map(AdminAccessRecord::getUserId)
                .map(userId -> userId.contains("-") ? userId.substring(userId.indexOf('-') + 1) : "")
                .mapToInt(value -> {
                    try {
                        return Integer.parseInt(value);
                    } catch (NumberFormatException exception) {
                        return 100;
                    }
                })
                .max()
                .orElse(100) + 1;
        return profile.getUserIdPrefix() + "-" + String.format("%03d", nextSuffix);
    }

    private String buildOrganizationValue(PersonFormController.AccountFormData formData) {
        if (formData.roleDetail().isBlank()) {
            return formData.organization();
        }
        return formData.organization() + " - " + formData.roleDetail();
    }

    private void notifyChanged(String message) {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
        notifyStatus(message);
    }

    private void notifyStatus(String message) {
        if (statusCallback != null) {
            statusCallback.accept(message);
        }
    }

    private void showDatabaseRequired() {
        AlertHelper.showError("Database Required", "Connect to PostgreSQL before changing system records.");
    }

    private record AccountFormResult(AccessProfile profile, PersonFormController.AccountFormData formData) {
    }
}
