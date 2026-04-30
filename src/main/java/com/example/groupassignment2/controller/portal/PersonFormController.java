package com.example.groupassignment2.controller.portal;

import com.example.groupassignment2.model.AccessProfile;
import com.example.groupassignment2.model.AdminAccessRecord;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Locale;

public class PersonFormController {
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label userIdPreviewLabel;
    @FXML private Label portalPreviewLabel;
    @FXML private Label accessPreviewLabel;
    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label organizationLabel;
    @FXML private TextField organizationField;
    @FXML private Label roleSpecificLabel;
    @FXML private TextField roleSpecificField;
    @FXML private Label responsibilityPreviewLabel;

    private List<AccessProfile> profiles = List.of();
    private UserIdGenerator userIdGenerator;
    private AdminAccessRecord existingRecord;

    public void configure(List<AccessProfile> profiles, UserIdGenerator userIdGenerator, AdminAccessRecord existingRecord) {
        this.profiles = profiles;
        this.userIdGenerator = userIdGenerator;
        this.existingRecord = existingRecord;

        roleComboBox.setItems(FXCollections.observableArrayList(profiles.stream().map(AccessProfile::getProfileName).toList()));
        roleComboBox.setOnAction(event -> refreshRoleFields());

        if (existingRecord == null) {
            roleComboBox.getSelectionModel().selectFirst();
        } else {
            selectExistingRole();
            fullNameField.setText(existingRecord.getUserName());
            usernameField.setText(existingRecord.getLoginUsername());
            passwordField.setText(existingRecord.getLoginPassword());
            organizationField.setText(existingRecord.getOrganization());
            roleComboBox.setDisable(true);
        }
        refreshRoleFields();
    }

    public AccessProfile selectedProfile() {
        int index = roleComboBox.getSelectionModel().getSelectedIndex();
        if (index < 0 || index >= profiles.size()) {
            return null;
        }
        return profiles.get(index);
    }

    public AccountFormData getFormData() {
        return new AccountFormData(
                safe(fullNameField.getText()),
                safe(usernameField.getText()).toLowerCase(Locale.ROOT),
                safe(passwordField.getText()),
                safe(organizationField.getText()),
                safe(roleSpecificField.getText())
        );
    }

    public String validationMessage() {
        AccountFormData data = getFormData();
        if (selectedProfile() == null) {
            return "Select a role.";
        }
        if (data.fullName().isBlank() || data.username().isBlank() || data.password().isBlank() || data.organization().isBlank()) {
            return "Full name, username, password, and organization are required.";
        }
        return "";
    }

    private void refreshRoleFields() {
        AccessProfile profile = selectedProfile();
        if (profile == null) {
            return;
        }

        userIdPreviewLabel.setText(existingRecord == null ? userIdGenerator.generate(profile) : existingRecord.getUserId());
        portalPreviewLabel.setText(resolvePortalName(profile));
        accessPreviewLabel.setText(resolveAccessLevel(profile));
        responsibilityPreviewLabel.setText(profile.describeResponsibilities());
        organizationLabel.setText(resolveOrganizationLabel(profile));
        organizationField.setPromptText(resolveOrganizationPrompt(profile));
        roleSpecificLabel.setText(resolveRoleSpecificLabel(profile));
        roleSpecificField.setPromptText(resolveRoleSpecificPrompt(profile));
    }

    private void selectExistingRole() {
        for (int index = 0; index < profiles.size(); index++) {
            if (existingRecord.getRoleCode().toUpperCase(Locale.ROOT).startsWith(profiles.get(index).getUserIdPrefix())) {
                roleComboBox.getSelectionModel().select(index);
                return;
            }
        }
        roleComboBox.getSelectionModel().selectFirst();
    }

    private String resolveAccessLevel(AccessProfile profile) {
        return profile.getProfileName() + " Access";
    }

    private String resolvePortalName(AccessProfile profile) {
        return switch (profile.getUserIdPrefix()) {
            case "ADM" -> "System Admin Portal";
            case "WRK" -> "Workshop Portal";
            case "CUS" -> "Customer Portal";
            case "INS" -> "Insurance Portal";
            case "POL" -> "Police Portal";
            default -> profile.getProfileName() + " Portal";
        };
    }

    private String resolveOrganizationLabel(AccessProfile profile) {
        return switch (profile.getUserIdPrefix()) {
            case "ADM" -> "Admin Office";
            case "WRK" -> "Workshop Name";
            case "CUS" -> "Customer Group";
            case "INS" -> "Insurance Company";
            case "POL" -> "Police Station";
            default -> "Organization";
        };
    }

    private String resolveOrganizationPrompt(AccessProfile profile) {
        return "Enter " + resolveOrganizationLabel(profile).toLowerCase(Locale.ROOT);
    }

    private String resolveRoleSpecificLabel(AccessProfile profile) {
        return switch (profile.getUserIdPrefix()) {
            case "ADM" -> "Admin Section";
            case "WRK" -> "Service Area";
            case "CUS" -> "Contact Reference";
            case "INS" -> "Policy Desk";
            case "POL" -> "Officer Unit";
            default -> "Role Detail";
        };
    }

    private String resolveRoleSpecificPrompt(AccessProfile profile) {
        return "Enter " + resolveRoleSpecificLabel(profile).toLowerCase(Locale.ROOT);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public record AccountFormData(String fullName, String username, String password, String organization, String roleDetail) {
    }

    @FunctionalInterface
    public interface UserIdGenerator {
        String generate(AccessProfile profile);
    }
}
