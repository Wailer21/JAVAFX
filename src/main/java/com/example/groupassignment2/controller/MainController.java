package com.example.groupassignment2.controller;

import com.example.groupassignment2.controller.portal.AdminDashboardController;
import com.example.groupassignment2.controller.portal.CustomerDashboardController;
import com.example.groupassignment2.controller.portal.InsuranceDashboardController;
import com.example.groupassignment2.controller.portal.PoliceDashboardController;
import com.example.groupassignment2.controller.portal.WorkshopDashboardController;
import com.example.groupassignment2.model.AccessProfile;
import com.example.groupassignment2.model.AdminAccessRecord;
import com.example.groupassignment2.model.AdminProfile;
import com.example.groupassignment2.model.AdminUser;
import com.example.groupassignment2.model.Customer;
import com.example.groupassignment2.model.CustomerProfile;
import com.example.groupassignment2.model.CustomerQuery;
import com.example.groupassignment2.model.CustomerUser;
import com.example.groupassignment2.model.InsuranceProfile;
import com.example.groupassignment2.model.InsuranceRecord;
import com.example.groupassignment2.model.InsuranceUser;
import com.example.groupassignment2.model.PoliceProfile;
import com.example.groupassignment2.model.PoliceReport;
import com.example.groupassignment2.model.PoliceUser;
import com.example.groupassignment2.model.ServiceRecord;
import com.example.groupassignment2.model.SystemSnapshot;
import com.example.groupassignment2.model.User;
import com.example.groupassignment2.model.Vehicle;
import com.example.groupassignment2.model.VehicleOwnerView;
import com.example.groupassignment2.model.Violation;
import com.example.groupassignment2.model.WorkshopProfile;
import com.example.groupassignment2.model.WorkshopUser;
import com.example.groupassignment2.service.ReportFileService;
import com.example.groupassignment2.service.VehicleSystemService;
import com.example.groupassignment2.util.AlertHelper;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public class MainController {
    private static final String BUILT_IN_ADMIN_USER_ID = "ADM-001";
    private static final String BUILT_IN_ADMIN_USERNAME = "wailer13";
    private static final String BUILT_IN_ADMIN_PASSWORD = "P@ssword10";

    private final VehicleSystemService vehicleSystemService = new VehicleSystemService();
    private final ReportFileService reportFileService = new ReportFileService();

    @FXML private StackPane portalContentHost;
    @FXML private StackPane loginContentHost;
    @FXML private Label dbStatusLabel;
    @FXML private Text portalTitleText;
    @FXML private Label portalSubtitleLabel;
    @FXML private Label portalBadgeLabel;
    @FXML private Label sessionUserLabel;
    @FXML private Label sessionRoleLabel;
    @FXML private Label currentModuleLabel;
    @FXML private Label portalWorkspaceLabel;
    @FXML private Label vehicleCountLabel;
    @FXML private Label serviceCountLabel;
    @FXML private Label ownerCountLabel;
    @FXML private Label insuranceCountLabel;
    @FXML private Label openCasesLabel;
    @FXML private ProgressBar complianceProgressBar;
    @FXML private ProgressIndicator complianceProgressIndicator;
    @FXML private Label selectedRoleLabel;
    @FXML private Label selectedRoleDescriptionLabel;
    @FXML private Label portalFocusTitleLabel;
    @FXML private Label portalFocusDescriptionLabel;
    @FXML private TextField lookupField;
    @FXML private Label lookupResultLabel;
    @FXML private TextArea lookupResultArea;
    @FXML private Pagination vehiclePagination;
    @FXML private VBox activityFeedBox;
    @FXML private Label environmentStatusLabel;
    @FXML private Label accessScopeLabel;
    @FXML private Label activityStatusLabel;
    @FXML private Button refreshButton;
    @FXML private Button exportButton;
    @FXML private Button logoutButton;
    @FXML private BorderPane workspacePane;
    @FXML private BorderPane loginPage;

    private final List<AccessProfile> accessProfiles = List.of(
            new AdminProfile(),
            new WorkshopProfile(),
            new CustomerProfile(),
            new InsuranceProfile(),
            new PoliceProfile()
    );

    private final ObservableList<AdminAccessRecord> adminItems = FXCollections.observableArrayList();
    private final ObservableList<Vehicle> vehicleItems = FXCollections.observableArrayList();
    private final ObservableList<ServiceRecord> serviceItems = FXCollections.observableArrayList();
    private final ObservableList<Customer> customerItems = FXCollections.observableArrayList();
    private final ObservableList<CustomerQuery> queryItems = FXCollections.observableArrayList();
    private final ObservableList<InsuranceRecord> insuranceItems = FXCollections.observableArrayList();
    private final ObservableList<VehicleOwnerView> ownershipItems = FXCollections.observableArrayList();
    private final ObservableList<PoliceReport> reportItems = FXCollections.observableArrayList();
    private final ObservableList<Violation> violationItems = FXCollections.observableArrayList();

    private SystemSnapshot currentSnapshot;
    private AccessProfile currentProfile;
    private String currentUserId = "";
    private String currentDisplayName = "Guest";

    private LoginViewController loginViewController;
    private AdminDashboardController adminController;
    private WorkshopDashboardController workshopController;
    private CustomerDashboardController customerController;
    private InsuranceDashboardController insuranceController;
    private PoliceDashboardController policeController;

    @FXML
    public void initialize() {
        configureVisualEffects();
        configureRoles();
        loadLoginView();
        loadPortalViews();
        refreshData();
        showLoggedOutState();
        Platform.runLater(() -> {
            if (loginViewController != null) {
                loginViewController.requestFocus();
            }
        });
    }

    private void configureVisualEffects() {
        exportButton.setEffect(new DropShadow(18, Color.rgb(15, 23, 42, 0.35)));
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(1.5), refreshButton);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.35);
        fadeTransition.setCycleCount(Animation.INDEFINITE);
        fadeTransition.setAutoReverse(true);
        fadeTransition.play();
    }

    private void configureRoles() {
        AccessProfile profile = accessProfiles.get(0);
        selectedRoleLabel.setText(profile.getProfileName());
        selectedRoleDescriptionLabel.setText(profile.describeResponsibilities());
    }

    private void loadLoginView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/groupassignment2/login-view.fxml"));
            Node view = loader.load();
            loginViewController = loader.getController();
            loginViewController.setLoginHandler(this::handleLogin);
            loginContentHost.getChildren().setAll(view);
        } catch (IOException exception) {
            throw new RuntimeException("Failed to load login view", exception);
        }
    }

    private void loadPortalViews() {
        adminController = loadPortal("/com/example/groupassignment2/admin-dashboard.fxml");
        workshopController = loadPortal("/com/example/groupassignment2/workshop-dashboard.fxml");
        customerController = loadPortal("/com/example/groupassignment2/customer-dashboard.fxml");
        insuranceController = loadPortal("/com/example/groupassignment2/insurance-dashboard.fxml");
        policeController = loadPortal("/com/example/groupassignment2/police-dashboard.fxml");
    }

    @SuppressWarnings("unchecked")
    private <T> T loadPortal(String resource) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(resource));
            Node view = loader.load();
            portalContentHost.getChildren().add(view);
            view.setVisible(false);
            view.setManaged(false);
            return loader.getController();
        } catch (IOException exception) {
            throw new RuntimeException("Failed to load portal view: " + resource, exception);
        }
    }

    @FXML
    private void refreshData() {
        currentSnapshot = vehicleSystemService.loadSnapshot();
        adminItems.setAll(currentSnapshot.getAdminAccessRecords());
        vehicleItems.setAll(currentSnapshot.getVehicles());
        serviceItems.setAll(currentSnapshot.getServiceRecords());
        customerItems.setAll(currentSnapshot.getCustomers());
        queryItems.setAll(currentSnapshot.getCustomerQueries());
        insuranceItems.setAll(currentSnapshot.getInsuranceRecords());
        ownershipItems.setAll(currentSnapshot.getVehicleOwnerViews());
        reportItems.setAll(currentSnapshot.getPoliceReports());
        violationItems.setAll(currentSnapshot.getViolations());
        configurePortalControllers();
        refreshShellData();
        refreshSessionView();
    }

    private void configurePortalControllers() {
        boolean databaseConnected = currentSnapshot != null && currentSnapshot.isDatabaseConnected();
        adminController.configure(adminItems, accessProfiles, vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
        workshopController.configure(vehicleItems, customerItems, serviceItems, vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
        customerController.configure(getCurrentCustomerDetails(), getCurrentCustomerVehicles(), getCurrentCustomerQueries(), queryItems, resolveCurrentCustomerId(), vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
        insuranceController.configure(insuranceItems, ownershipItems, vehicleItems, vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
        policeController.configure(FXCollections.observableArrayList(ownershipItems), reportItems, violationItems, vehicleItems, currentDisplayName, vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
    }

    private void refreshAllAfterPortalChange() {
        refreshShellData();
        boolean databaseConnected = currentSnapshot != null && currentSnapshot.isDatabaseConnected();
        customerController.configure(getCurrentCustomerDetails(), getCurrentCustomerVehicles(), getCurrentCustomerQueries(), queryItems, resolveCurrentCustomerId(), vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
    }

    private void refreshShellData() {
        dbStatusLabel.setText(currentSnapshot == null ? "No data source loaded" : currentSnapshot.getDataSourceMessage());
        vehicleCountLabel.setText(String.valueOf(vehicleItems.size()));
        serviceCountLabel.setText(String.valueOf(serviceItems.size()));
        ownerCountLabel.setText(String.valueOf(customerItems.size()));
        insuranceCountLabel.setText(String.valueOf(insuranceItems.size()));
        long unpaidCases = violationItems.stream().filter(v -> "Unpaid".equalsIgnoreCase(v.getStatus())).count();
        openCasesLabel.setText(String.valueOf(unpaidCases));
        double complianceRatio = violationItems.isEmpty() ? 1.0 : (double) (violationItems.size() - unpaidCases) / violationItems.size();
        complianceProgressBar.setProgress(complianceRatio);
        complianceProgressIndicator.setProgress(complianceRatio);
        lookupResultLabel.setText("Lookup ready");
        lookupResultArea.setText("Enter a user ID like ADM-001 or a registration like ND 45911.");
        buildActivityFeed();
        configurePagination();
    }

    private void buildActivityFeed() {
        activityFeedBox.getChildren().clear();
        List<String> lines = new ArrayList<>();
        adminItems.forEach(record -> lines.add("Admin access: " + record.getUserId() + " for " + record.getUserName()));
        serviceItems.forEach(record -> lines.add("Workshop service: vehicle " + record.getVehicleId() + " received " + record.getServiceType()));
        insuranceItems.forEach(record -> lines.add("Insurance record: " + record.getPolicyNumber() + " is " + record.getInsuranceStatus()));
        violationItems.forEach(record -> lines.add("Police action: " + record.getViolationType() + " is " + record.getStatus()));

        for (int index = 0; index < 20; index++) {
            String text = index < lines.size()
                    ? "Activity " + (index + 1) + ": " + lines.get(index)
                    : "Activity " + (index + 1) + ": Awaiting more records from connected modules";
            Label item = new Label(text);
            item.getStyleClass().add("feed-item");
            item.setWrapText(true);
            activityFeedBox.getChildren().add(item);
        }
    }

    private void configurePagination() {
        int pageCount = Math.max(1, vehicleItems.size());
        vehiclePagination.setPageCount(pageCount);
        vehiclePagination.setCurrentPageIndex(0);
        vehiclePagination.setPageFactory(pageIndex -> createVehiclePage(pageIndex));
    }

    private VBox createVehiclePage(int pageIndex) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(16));
        box.getStyleClass().add("page-card");
        if (vehicleItems.isEmpty()) {
            box.getChildren().add(new Label("No vehicles available to display."));
            return box;
        }
        Vehicle vehicle = vehicleItems.get(pageIndex);
        Optional<Customer> owner = customerItems.stream().filter(customer -> customer.getCustomerId() == vehicle.getOwnerId()).findFirst();
        Optional<InsuranceRecord> insurance = insuranceItems.stream().filter(record -> record.getVehicleId() == vehicle.getVehicleId()).findFirst();
        Text title = new Text(vehicle.getRegistrationNumber());
        title.getStyleClass().add("page-title");
        box.getChildren().addAll(
                title,
                new Label("Vehicle: " + vehicle.getDisplayName()),
                new Label("Owner: " + owner.map(Customer::getName).orElse("Unknown owner")),
                new Label("Insurance: " + insurance.map(InsuranceRecord::getInsuranceStatus).orElse("No policy found")),
                new Label("Role portals: Admin, Workshop, Customer, Insurance, Police")
        );
        return box;
    }

    private void handleLogin(String usernameInput, String passwordInput) {
        String username = usernameInput == null ? "" : usernameInput.trim();
        String password = passwordInput == null ? "" : passwordInput.trim();
        if (username.isBlank() || password.isBlank()) {
            loginViewController.setHelpText("Enter the username and password created for this account.");
            return;
        }

        if (BUILT_IN_ADMIN_USERNAME.equalsIgnoreCase(username) && BUILT_IN_ADMIN_PASSWORD.equals(password)) {
            openAuthenticatedSession(buildHardcodedAdminAccount(), "System admin authenticated successfully");
            return;
        }

        Optional<AdminAccessRecord> matchedAccount = adminItems.stream()
                .filter(record -> username.equalsIgnoreCase(record.getLoginUsername()))
                .findFirst();
        if (matchedAccount.isEmpty()) {
            loginViewController.setHelpText("Username not found. Ask the system admin to create or verify the account.");
            return;
        }

        AdminAccessRecord account = matchedAccount.get();
        if (!account.getLoginPassword().equals(password)) {
            loginViewController.setHelpText("Incorrect password. Enter the password assigned by the system admin.");
            return;
        }
        if (!account.isActive()) {
            loginViewController.setHelpText("This account is currently disabled. Contact the system admin.");
            return;
        }

        AccessProfile matchedProfile = resolveProfile(account);
        if (matchedProfile == null) {
            loginViewController.setHelpText("This account has no valid role mapping yet. Update it from the admin portal.");
            return;
        }

        openAuthenticatedSession(account, "Session authenticated successfully");
    }

    private void openAuthenticatedSession(AdminAccessRecord account, String statusMessage) {
        AccessProfile matchedProfile = resolveProfile(account);
        currentProfile = matchedProfile;
        currentUserId = account.getUserId();
        currentDisplayName = account.getUserName();
        loginPage.setVisible(false);
        loginPage.setManaged(false);
        workspacePane.setVisible(true);
        workspacePane.setManaged(true);
        workspacePane.setDisable(false);
        updatePortalBranding();
        updatePortalDashboard();
        configurePortalControllers();
        refreshSessionView();
        openDefaultModuleForProfile();
        setStatus(statusMessage + ". " + createSessionUser(account).accessSystem());
    }

    private User createSessionUser(AdminAccessRecord account) {
        String roleCode = account.getRoleCode() == null ? "" : account.getRoleCode().toUpperCase(Locale.ROOT);
        if (roleCode.startsWith("ADM")) return new AdminUser(account.getUserId(), account.getUserName());
        if (roleCode.startsWith("WRK")) return new WorkshopUser(account.getUserId(), account.getUserName());
        if (roleCode.startsWith("CUS")) return new CustomerUser(account.getUserId(), account.getUserName());
        if (roleCode.startsWith("INS")) return new InsuranceUser(account.getUserId(), account.getUserName());
        if (roleCode.startsWith("POL")) return new PoliceUser(account.getUserId(), account.getUserName());
        return new CustomerUser(account.getUserId(), account.getUserName());
    }

    @FXML
    private void handleLogout() {
        showLoggedOutState();
    }

    private void showPortal(int index, String title) {
        for (int i = 0; i < portalContentHost.getChildren().size(); i++) {
            Node child = portalContentHost.getChildren().get(i);
            boolean active = i == index;
            child.setVisible(active);
            child.setManaged(active);
        }
        currentModuleLabel.setText(title);
        portalWorkspaceLabel.setText(getPortalName(currentProfile));
        setStatus(title + " opened");
    }

    private void openDefaultModuleForProfile() {
        if (currentProfile == null) {
            return;
        }
        if (currentProfile.canAccess("admin")) {
            showPortal(0, "System Admin Dashboard");
        } else if (currentProfile.canAccess("workshop")) {
            showPortal(1, "Workshop Dashboard");
        } else if (currentProfile.canAccess("customer")) {
            showPortal(2, "Customer Dashboard");
        } else if (currentProfile.canAccess("insurance")) {
            showPortal(3, "Insurance Dashboard");
        } else if (currentProfile.canAccess("police")) {
            showPortal(4, "Police Dashboard");
        }
    }

    @FXML
    private void handleLookup() {
        String rawInput = lookupField.getText() == null ? "" : lookupField.getText().trim();
        if (rawInput.isBlank()) {
            lookupResultLabel.setText("Lookup failed");
            lookupResultArea.setText("Please enter a user ID or registration number.");
            return;
        }
        String normalizedInput = rawInput.toUpperCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
        Optional<AdminAccessRecord> accessMatch = adminItems.stream().filter(record -> record.getUserId().equalsIgnoreCase(normalizedInput)).findFirst();
        if (accessMatch.isPresent()) {
            AdminAccessRecord record = accessMatch.get();
            lookupResultLabel.setText("User access found");
            lookupResultArea.setText("User ID: " + record.getUserId() + "\nRole: " + record.getRoleCode() + "\nName: " + record.getUserName() + "\nUsername: " + record.getLoginUsername() + "\nOrganization: " + record.getOrganization() + "\nAccess level: " + record.getAccessLevel() + "\nStatus: " + record.getAccessStatus());
            setStatus("Lookup completed for " + record.getUserId());
            return;
        }
        Optional<VehicleOwnerView> vehicleMatch = ownershipItems.stream()
                .filter(view -> normalizeRegistration(view.getRegistrationNumber()).equals(normalizeRegistration(normalizedInput))
                        || matchesVehicleId(view, normalizedInput))
                .findFirst();
        if (vehicleMatch.isPresent()) {
            VehicleOwnerView view = vehicleMatch.get();
            Optional<Vehicle> vehicle = vehicleItems.stream()
                    .filter(item -> normalizeRegistration(item.getRegistrationNumber()).equals(normalizeRegistration(view.getRegistrationNumber())))
                    .findFirst();
            long reportCount = vehicle.map(item -> reportItems.stream().filter(report -> report.getVehicleId() == item.getVehicleId()).count()).orElse(0L);
            long violationCount = vehicle.map(item -> violationItems.stream().filter(violation -> violation.getVehicleId() == item.getVehicleId()).count()).orElse(0L);
            lookupResultLabel.setText("Vehicle found");
            String resultText = "Registration: " + view.getRegistrationNumber()
                    + "\nVehicle: " + view.getVehicleName()
                    + "\nOwner: " + view.getOwnerName()
                    + "\nPhone: " + view.getPhone()
                    + "\nEmail: " + view.getEmail()
                    + "\nInsurance: " + view.getInsuranceStatus()
                    + "\nPolice reports: " + reportCount
                    + "\nViolations: " + violationCount;
            lookupResultArea.setText(resultText);
            AlertHelper.showInfo("Vehicle Identification Result", resultText);
            setStatus("Lookup completed for " + view.getRegistrationNumber());
            return;
        }
        lookupResultLabel.setText("No result");
        lookupResultArea.setText("No matching user ID or vehicle registration was found.");
    }

    private String normalizeRegistration(String value) {
        return value == null ? "" : value.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
    }

    private boolean matchesVehicleId(VehicleOwnerView view, String value) {
        try {
            int vehicleId = Integer.parseInt(value.trim());
            return vehicleItems.stream()
                    .filter(vehicle -> vehicle.getVehicleId() == vehicleId)
                    .anyMatch(vehicle -> normalizeRegistration(vehicle.getRegistrationNumber()).equals(normalizeRegistration(view.getRegistrationNumber())));
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    @FXML
    private void exportSnapshot() {
        if (currentSnapshot == null) {
            AlertHelper.showError("No Data", "Load data before exporting the system report.");
            return;
        }
        try {
            Path output = reportFileService.exportSnapshot(currentSnapshot);
            AlertHelper.showInfo("Export Complete", "Report saved to:\n" + output);
            setStatus("System report exported");
        } catch (IOException exception) {
            AlertHelper.showError("Export Failed", "Could not write the report file.\n" + exception.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void showAbout() {
        AlertHelper.showInfo("About Vehicle Identification System", "JavaFX MVC application with separate FXML dashboards for Admin, Workshop, Customer, Insurance, and Police users.");
    }

    private void refreshSessionView() {
        boolean loggedIn = currentProfile != null;
        sessionUserLabel.setText(loggedIn ? currentDisplayName + " (" + currentUserId + ")" : "No user logged in");
        sessionRoleLabel.setText(loggedIn ? currentProfile.getProfileName() : "Locked");
        portalWorkspaceLabel.setText(loggedIn ? getPortalName(currentProfile) : "Locked");
        accessScopeLabel.setText(loggedIn ? "Access Scope: " + String.join(", ", currentProfile.allowedModules()) : "Access Scope: none");
        environmentStatusLabel.setText(currentSnapshot != null && currentSnapshot.isDatabaseConnected() ? "Environment: Live JDBC connection" : "Environment: PostgreSQL unavailable");
        logoutButton.setDisable(!loggedIn);
    }

    private void showLoggedOutState() {
        currentProfile = null;
        currentUserId = "";
        currentDisplayName = "Guest";
        loginPage.setVisible(true);
        loginPage.setManaged(true);
        workspacePane.setVisible(false);
        workspacePane.setManaged(false);
        workspacePane.setDisable(true);
        if (loginViewController != null) {
            loginViewController.clear();
            loginViewController.setHelpText("Enter your assigned account credentials to continue.");
        }
        updatePortalBranding();
        updatePortalDashboard();
        currentModuleLabel.setText("Locked");
        sessionUserLabel.setText("No user logged in");
        sessionRoleLabel.setText("Locked");
        portalWorkspaceLabel.setText("Locked");
        accessScopeLabel.setText("Access Scope: none");
        environmentStatusLabel.setText(currentSnapshot != null && currentSnapshot.isDatabaseConnected() ? "Environment: Live JDBC connection" : "Environment: PostgreSQL unavailable");
        setStatus("Awaiting authentication");
        logoutButton.setDisable(true);
        portalContentHost.getChildren().forEach(child -> {
            child.setVisible(false);
            child.setManaged(false);
        });
    }

    private void updatePortalBranding() {
        if (currentProfile == null) {
            portalTitleText.setText("Vehicle Identification System");
            portalSubtitleLabel.setText("Role-based vehicle records, ownership lookup, insurance tracking, and police verification.");
            portalBadgeLabel.setText("Portal Locked");
            return;
        }
        portalTitleText.setText(getPortalName(currentProfile));
        portalSubtitleLabel.setText(getPortalDescription(currentProfile));
        portalBadgeLabel.setText(getPortalName(currentProfile));
    }

    private void updatePortalDashboard() {
        if (currentProfile == null) {
            portalFocusTitleLabel.setText("Portal Dashboard Locked");
            portalFocusDescriptionLabel.setText("Log in to open the correct workspace for your role.");
            return;
        }
        if (currentProfile instanceof AdminProfile) {
            portalFocusTitleLabel.setText("System Admin Dashboard");
            portalFocusDescriptionLabel.setText("Manage users, permissions, and system-wide visibility from the admin portal.");
        } else if (currentProfile instanceof WorkshopProfile) {
            portalFocusTitleLabel.setText("Workshop Dashboard");
            portalFocusDescriptionLabel.setText("Register vehicles, manage service records, and review maintenance history.");
        } else if (currentProfile instanceof CustomerProfile) {
            portalFocusTitleLabel.setText("Customer Dashboard");
            portalFocusDescriptionLabel.setText("See owned vehicles, submit support questions, and review system responses.");
        } else if (currentProfile instanceof InsuranceProfile) {
            portalFocusTitleLabel.setText("Insurance Dashboard");
            portalFocusDescriptionLabel.setText("Capture policy records and track vehicle insurance status with a table-based workspace.");
        } else if (currentProfile instanceof PoliceProfile) {
            portalFocusTitleLabel.setText("Police Dashboard");
            portalFocusDescriptionLabel.setText("Search vehicles quickly, view reports, and record violations or theft incidents.");
        }
    }

    private String getPortalName(AccessProfile profile) {
        if (profile instanceof AdminProfile) return "System Admin Portal";
        if (profile instanceof WorkshopProfile) return "Workshop Portal";
        if (profile instanceof CustomerProfile) return "Customer Portal";
        if (profile instanceof InsuranceProfile) return "Insurance Portal";
        if (profile instanceof PoliceProfile) return "Police Portal";
        return "Vehicle Identification Portal";
    }

    private String getPortalDescription(AccessProfile profile) {
        if (profile instanceof AdminProfile) return "Manage accounts, permissions, and system-wide oversight from the administrator workspace.";
        if (profile instanceof WorkshopProfile) return "Capture vehicle registration and maintenance operations through the workshop workspace.";
        if (profile instanceof CustomerProfile) return "Give customers a clean workspace to see vehicles, send queries, and read responses.";
        if (profile instanceof InsuranceProfile) return "Track policy status and vehicle insurance records in a dedicated insurance workspace.";
        if (profile instanceof PoliceProfile) return "Search vehicles and record investigations from a dedicated police operations workspace.";
        return "Secure vehicle intelligence workspace.";
    }

    private String resolveDisplayName(String userId, AccessProfile profile) {
        Optional<AdminAccessRecord> accessRecord = adminItems.stream().filter(record -> record.getUserId().equalsIgnoreCase(userId)).findFirst();
        return accessRecord.map(AdminAccessRecord::getUserName).orElse(profile.getProfileName() + " User");
    }

    private AccessProfile resolveProfile(AdminAccessRecord accessRecord) {
        String roleCode = accessRecord.getRoleCode() == null || accessRecord.getRoleCode().isBlank()
                ? accessRecord.getUserId()
                : accessRecord.getRoleCode();
        return accessProfiles.stream()
                .filter(profile -> roleCode.toUpperCase(Locale.ROOT).startsWith(profile.getUserIdPrefix()))
                .findFirst()
                .orElse(null);
    }

    private AdminAccessRecord buildHardcodedAdminAccount() {
        return new AdminAccessRecord(
                1,
                BUILT_IN_ADMIN_USER_ID,
                "ADM",
                "System Administrator",
                BUILT_IN_ADMIN_USERNAME,
                BUILT_IN_ADMIN_PASSWORD,
                "System Office",
                "Full Control",
                "Active"
        );
    }

    private Integer resolveCurrentCustomerId() {
        return customerItems.stream()
                .filter(customer -> customer.getName().equalsIgnoreCase(currentDisplayName))
                .map(Customer::getCustomerId)
                .findFirst()
                .orElse(null);
    }

    private ObservableList<Vehicle> getCurrentCustomerVehicles() {
        Integer customerId = resolveCurrentCustomerId();
        if (customerId == null) {
            return FXCollections.observableArrayList();
        }
        return FXCollections.observableArrayList(vehicleItems.stream().filter(vehicle -> vehicle.getOwnerId() == customerId).toList());
    }

    private ObservableList<Customer> getCurrentCustomerDetails() {
        Integer customerId = resolveCurrentCustomerId();
        if (customerId == null) {
            return FXCollections.observableArrayList();
        }
        return FXCollections.observableArrayList(customerItems.stream().filter(customer -> customer.getCustomerId() == customerId).toList());
    }

    private ObservableList<CustomerQuery> getCurrentCustomerQueries() {
        Integer customerId = resolveCurrentCustomerId();
        if (customerId == null) {
            return FXCollections.observableArrayList();
        }
        return FXCollections.observableArrayList(queryItems.stream().filter(query -> query.getCustomerId() == customerId).toList());
    }

    private void setStatus(String message) {
        activityStatusLabel.setText(message);
    }
}
