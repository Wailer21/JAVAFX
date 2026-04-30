package com.example.groupassignment2.controller.portal;

import com.example.groupassignment2.model.AccessProfile;
import com.example.groupassignment2.model.AdminAccessRecord;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
    @FXML private VBox roleSpecificFieldsBox;
    @FXML private Label responsibilityPreviewLabel;
    @FXML private Label vehicleSectionLabel;
    @FXML private Label addressLabel;
    @FXML private TextField addressField;
    @FXML private Label phoneLabel;
    @FXML private TextField phoneField;
    @FXML private Label emailLabel;
    @FXML private TextField emailField;
    @FXML private Label registrationLabel;
    @FXML private TextField registrationField;
    @FXML private Label makeLabel;
    @FXML private TextField makeField;
    @FXML private Label modelLabel;
    @FXML private TextField modelField;
    @FXML private Label yearLabel;
    @FXML private TextField yearField;

    private final Map<String, TextField> dynamicFields = new LinkedHashMap<>();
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
                collectRoleDetails(),
                safe(addressField.getText()),
                safe(phoneField.getText()),
                safe(emailField.getText()).toLowerCase(Locale.ROOT),
                safe(registrationField.getText()).toUpperCase(Locale.ROOT),
                safe(makeField.getText()),
                safe(modelField.getText()),
                safe(yearField.getText())
        );
    }

    public String validationMessage() {
        AccountFormData data = getFormData();
        AccessProfile profile = selectedProfile();
        if (profile == null) {
            return "Select a role.";
        }
        if (data.fullName().isBlank() || data.username().isBlank() || data.password().isBlank()
                || data.organization().isBlank() || data.address().isBlank() || data.phone().isBlank() || data.email().isBlank()) {
            return "Full name, username, password, organization, phone, email, and address are required.";
        }
        String commonValidation = validateCommonContactFields(data);
        if (!commonValidation.isBlank()) {
            return commonValidation;
        }
        if (requiresVehicleDetails(profile)) {
            String vehicleValidation = validateVehicleFields(data);
            if (!vehicleValidation.isBlank()) {
                return vehicleValidation;
            }
        }
        return validateRoleDetails(profile, data.roleDetails());
    }

    private String validateCommonContactFields(AccountFormData data) {
        if (!data.email().contains("@") || !data.email().matches("(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")) {
            return "Enter a valid email address.";
        }
        if (!data.phone().matches("^[0-9+() -]{7,30}$")) {
            return "Enter a valid phone number.";
        }
        return "";
    }

    private String validateVehicleFields(AccountFormData data) {
        if (data.registrationNumber().isBlank() || data.make().isBlank() || data.model().isBlank() || data.year().isBlank()) {
            return "Vehicle registration, make, model, and year are required for customer accounts.";
        }
        int vehicleYear = parseYear(data.year());
        if (vehicleYear < 1980 || vehicleYear > Year.now().getValue() + 1) {
            return "Enter a valid vehicle year.";
        }
        return "";
    }

    private String validateRoleDetails(AccessProfile profile, Map<String, String> roleDetails) {
        return switch (profile.getUserIdPrefix()) {
            case "CUS" -> "";
            case "POL" -> requireFields(roleDetails, "badge_number", "rank", "station_name");
            case "WRK" -> {
                String missing = requireFields(roleDetails, "workshop_name", "specialization", "years_experience");
                if (!missing.isBlank()) {
                    yield missing;
                }
                int years = parseYear(roleDetails.get("years_experience"));
                yield years < 0 ? "Years of experience must be a positive number." : "";
            }
            case "INS" -> requireFields(roleDetails, "company_name", "license_number", "policy_specialization");
            case "ADM" -> requireFields(roleDetails, "admin_section");
            default -> "";
        };
    }

    private String requireFields(Map<String, String> values, String... keys) {
        for (String key : keys) {
            if (values.getOrDefault(key, "").isBlank()) {
                return labelFor(key) + " is required.";
            }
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
        rebuildRoleSpecificFields(profile);
        setVehicleFieldsVisible(requiresVehicleDetails(profile));
    }

    private void rebuildRoleSpecificFields(AccessProfile profile) {
        roleSpecificFieldsBox.getChildren().clear();
        dynamicFields.clear();
        roleSpecificFieldDefinitions(profile).forEach((key, prompt) -> {
            TextField field = new TextField();
            field.setPromptText(prompt);
            dynamicFields.put(key, field);

            GridPane row = new GridPane();
            row.setHgap(10);
            row.add(new Label(labelFor(key)), 0, 0);
            row.add(field, 1, 0);
            roleSpecificFieldsBox.getChildren().add(row);
        });
    }

    private Map<String, String> roleSpecificFieldDefinitions(AccessProfile profile) {
        Map<String, String> fields = new LinkedHashMap<>();
        switch (profile.getUserIdPrefix()) {
            case "CUS" -> fields.put("customer_notes", "Optional notes or preferences");
            case "POL" -> {
                fields.put("badge_number", "Enter badge number");
                fields.put("rank", "Enter rank");
                fields.put("station_name", "Enter station name");
            }
            case "WRK" -> {
                fields.put("workshop_name", "Enter workshop name");
                fields.put("specialization", "Enter specialization");
                fields.put("years_experience", "Enter years of experience");
            }
            case "INS" -> {
                fields.put("company_name", "Enter company name");
                fields.put("license_number", "Enter license number");
                fields.put("policy_specialization", "Enter policy specialization");
            }
            case "ADM" -> fields.put("admin_section", "Enter admin section");
            default -> fields.put("role_detail", "Enter role detail");
        }
        return fields;
    }

    private Map<String, String> collectRoleDetails() {
        Map<String, String> values = new LinkedHashMap<>();
        dynamicFields.forEach((key, field) -> values.put(key, safe(field.getText())));
        return values;
    }

    private boolean requiresVehicleDetails(AccessProfile profile) {
        return existingRecord == null && profile != null && "CUS".equals(profile.getUserIdPrefix());
    }

    private void setVehicleFieldsVisible(boolean visible) {
        vehicleSectionLabel.setVisible(visible);
        vehicleSectionLabel.setManaged(visible);
        addressLabel.setVisible(visible);
        addressLabel.setManaged(visible);
        addressField.setVisible(visible);
        addressField.setManaged(visible);
        phoneLabel.setVisible(visible);
        phoneLabel.setManaged(visible);
        phoneField.setVisible(visible);
        phoneField.setManaged(visible);
        emailLabel.setVisible(visible);
        emailLabel.setManaged(visible);
        emailField.setVisible(visible);
        emailField.setManaged(visible);
        registrationLabel.setVisible(visible);
        registrationLabel.setManaged(visible);
        registrationField.setVisible(visible);
        registrationField.setManaged(visible);
        makeLabel.setVisible(visible);
        makeLabel.setManaged(visible);
        makeField.setVisible(visible);
        makeField.setManaged(visible);
        modelLabel.setVisible(visible);
        modelLabel.setManaged(visible);
        modelField.setVisible(visible);
        modelField.setManaged(visible);
        yearLabel.setVisible(visible);
        yearLabel.setManaged(visible);
        yearField.setVisible(visible);
        yearField.setManaged(visible);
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

    private String labelFor(String key) {
        return switch (key) {
            case "customer_notes" -> "Customer Notes";
            case "badge_number" -> "Badge Number";
            case "rank" -> "Rank";
            case "station_name" -> "Station Name";
            case "workshop_name" -> "Workshop Name";
            case "specialization" -> "Specialization";
            case "years_experience" -> "Years Experience";
            case "company_name" -> "Company Name";
            case "license_number" -> "License Number";
            case "policy_specialization" -> "Policy Specialization";
            case "admin_section" -> "Admin Section";
            default -> "Role Detail";
        };
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private int parseYear(String yearText) {
        try {
            return Integer.parseInt(yearText);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    public record AccountFormData(
            String fullName,
            String username,
            String password,
            String organization,
            Map<String, String> roleDetails,
            String address,
            String phone,
            String email,
            String registrationNumber,
            String make,
            String model,
            String year
    ) {
    }

    @FunctionalInterface
    public interface UserIdGenerator {
        String generate(AccessProfile profile);
    }
}
