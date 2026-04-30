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
import com.example.groupassignment2.model.InsuranceClaim;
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
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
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
    private static final String CUSTOMER_DEFAULT_PASSWORD = "customer123";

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
    @FXML private VBox loginBrandPanel;
    @FXML private Label loginBrandTitle;
    @FXML private Label loginBrandSubtitle;
    @FXML private VBox loginBrandCard;
    @FXML private Label loginBrandFooter;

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
    private final ObservableList<InsuranceClaim> insuranceClaimItems = FXCollections.observableArrayList();
    private final ObservableList<InsuranceRecord> insuranceItems = FXCollections.observableArrayList();
    private final ObservableList<VehicleOwnerView> ownershipItems = FXCollections.observableArrayList();
    private final ObservableList<PoliceReport> reportItems = FXCollections.observableArrayList();
    private final ObservableList<Violation> violationItems = FXCollections.observableArrayList();

    private SystemSnapshot currentSnapshot;
    private AccessProfile currentProfile;
    private String currentUserId = "";
    private String currentDisplayName = "Guest";
    private Integer currentCustomerId;
    private boolean refreshInProgress;
    private boolean refreshQueued;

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
        configureLoginBrandAnimations();
    }

    private void configureLoginBrandAnimations() {
        playBrandEntrance(loginBrandTitle, -28, 0);
        playBrandEntrance(loginBrandSubtitle, -18, 130);
        playBrandEntrance(loginBrandCard, -12, 260);
        playBrandEntrance(loginBrandFooter, 18, 390);

        Timeline panelDrift = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(loginBrandPanel.translateYProperty(), 0),
                        new KeyValue(loginBrandPanel.opacityProperty(), 0.98)),
                new KeyFrame(Duration.seconds(3.2),
                        new KeyValue(loginBrandPanel.translateYProperty(), -8),
                        new KeyValue(loginBrandPanel.opacityProperty(), 1.0)),
                new KeyFrame(Duration.seconds(6.4),
                        new KeyValue(loginBrandPanel.translateYProperty(), 0),
                        new KeyValue(loginBrandPanel.opacityProperty(), 0.98))
        );
        panelDrift.setCycleCount(Animation.INDEFINITE);
        panelDrift.play();

        ScaleTransition cardPulse = new ScaleTransition(Duration.seconds(2.4), loginBrandCard);
        cardPulse.setFromX(1.0);
        cardPulse.setFromY(1.0);
        cardPulse.setToX(1.018);
        cardPulse.setToY(1.018);
        cardPulse.setAutoReverse(true);
        cardPulse.setCycleCount(Animation.INDEFINITE);
        cardPulse.play();

        FadeTransition footerPulse = new FadeTransition(Duration.seconds(1.6), loginBrandFooter);
        footerPulse.setFromValue(0.55);
        footerPulse.setToValue(1.0);
        footerPulse.setAutoReverse(true);
        footerPulse.setCycleCount(Animation.INDEFINITE);
        footerPulse.play();
    }

    private void playBrandEntrance(Node node, double fromX, int delayMillis) {
        node.setOpacity(0);
        node.setTranslateX(fromX);
        FadeTransition fade = new FadeTransition(Duration.millis(620), node);
        fade.setDelay(Duration.millis(delayMillis));
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(620), node);
        slide.setDelay(Duration.millis(delayMillis));
        slide.setFromX(fromX);
        slide.setToX(0);
        slide.setInterpolator(Interpolator.EASE_OUT);
        fade.play();
        slide.play();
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
        if (refreshInProgress) {
            refreshQueued = true;
            return;
        }
        refreshInProgress = true;
        refreshQueued = false;
        setLoadingState(true);

        Task<SystemSnapshot> refreshTask = new Task<>() {
            @Override
            protected SystemSnapshot call() {
                return vehicleSystemService.loadSnapshot();
            }
        };

        refreshTask.setOnSucceeded(event -> {
            applySnapshot(refreshTask.getValue());
            setStatus("System data is up to date.");
            setLoadingState(false);
            runQueuedRefreshIfNeeded();
        });
        refreshTask.setOnFailed(event -> {
            Throwable exception = refreshTask.getException();
            AlertHelper.showError("Refresh Failed", exception == null ? "The system could not refresh data." : exception.getMessage());
            setLoadingState(false);
            runQueuedRefreshIfNeeded();
        });

        Thread refreshThread = new Thread(refreshTask, "vehicle-system-refresh");
        refreshThread.setDaemon(true);
        refreshThread.start();
    }

    private void applySnapshot(SystemSnapshot snapshot) {
        currentSnapshot = snapshot;
        adminItems.setAll(snapshot.getAdminAccessRecords());
        vehicleItems.setAll(snapshot.getVehicles());
        serviceItems.setAll(snapshot.getServiceRecords());
        customerItems.setAll(snapshot.getCustomers());
        queryItems.setAll(snapshot.getCustomerQueries());
        insuranceClaimItems.setAll(snapshot.getInsuranceClaims());
        insuranceItems.setAll(snapshot.getInsuranceRecords());
        ownershipItems.setAll(snapshot.getVehicleOwnerViews());
        reportItems.setAll(snapshot.getPoliceReports());
        violationItems.setAll(snapshot.getViolations());
        configurePortalControllers();
        refreshShellData();
        refreshSessionView();
    }

    private void setLoadingState(boolean loading) {
        refreshInProgress = loading;
        refreshButton.setDisable(loading);
        complianceProgressIndicator.setProgress(loading ? ProgressIndicator.INDETERMINATE_PROGRESS : complianceProgressIndicator.getProgress());
        activityStatusLabel.setText(loading ? "Refreshing PostgreSQL data..." : "Ready");
    }

    private void runQueuedRefreshIfNeeded() {
        if (!refreshQueued) {
            return;
        }
        refreshData();
    }

    private void configurePortalControllers() {
        boolean databaseConnected = currentSnapshot != null && currentSnapshot.isDatabaseConnected();
        adminController.configure(adminItems, customerItems, vehicleItems, accessProfiles, vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
        workshopController.configure(vehicleItems, customerItems, serviceItems, queryItems, vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
        customerController.configure(getCurrentCustomerDetails(), getCurrentCustomerVehicles(), getCurrentCustomerQueries(), queryItems, resolveCurrentCustomerId(), vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
        insuranceController.configure(insuranceItems, insuranceClaimItems, ownershipItems, vehicleItems, customerItems, vehicleSystemService, databaseConnected, this::refreshData, this::setStatus);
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
            loginViewController.setHelpText("Enter your username and password.");
            return;
        }

        if (BUILT_IN_ADMIN_USERNAME.equalsIgnoreCase(username) && (BUILT_IN_ADMIN_PASSWORD.equals(password) || "admin123".equalsIgnoreCase(password))) {
            openAuthenticatedSession(buildHardcodedAdminAccount(), "System admin authenticated successfully");
            return;
        }

        Optional<AdminAccessRecord> matchedAccount = adminItems.stream()
                .filter(record -> username.equalsIgnoreCase(record.getLoginUsername()))
                .findFirst();
        if (matchedAccount.isEmpty()) {
            Optional<Customer> matchedCustomer = findCustomerLogin(username, password);
            if (matchedCustomer.isPresent()) {
                openCustomerSession(matchedCustomer.get());
                return;
            }
            loginViewController.setHelpText("Username not found or account is not registered.");
            return;
        }

        AdminAccessRecord account = matchedAccount.get();
        AccessProfile matchedProfile = resolveProfile(account);
        if (matchedProfile == null) {
            loginViewController.setHelpText("This account has no valid role mapping yet. Update it from the admin portal.");
            return;
        }
        if (!isAcceptedRolePassword(account, matchedProfile, password)) {
            loginViewController.setHelpText("Incorrect password.");
            return;
        }
        if (!account.isActive()) {
            loginViewController.setHelpText("This account is currently disabled. Contact the system admin.");
            return;
        }

        openAuthenticatedSession(account, "Session authenticated successfully");
    }

    private void openAuthenticatedSession(AdminAccessRecord account, String statusMessage) {
        AccessProfile matchedProfile = resolveProfile(account);
        currentProfile = matchedProfile;
        currentUserId = account.getUserId();
        currentDisplayName = account.getUserName();
        currentCustomerId = matchedProfile instanceof CustomerProfile ? findCustomerIdByName(account.getUserName()) : null;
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

    private Optional<Customer> findCustomerLogin(String username, String password) {
        if (!CUSTOMER_DEFAULT_PASSWORD.equalsIgnoreCase(password)) {
            return Optional.empty();
        }
        return customerItems.stream()
                .filter(customer -> username.equalsIgnoreCase(customer.getEmail()) || username.equalsIgnoreCase(customer.getName()))
                .findFirst();
    }

    private boolean isAcceptedRolePassword(AdminAccessRecord account, AccessProfile profile, String password) {
        return rolePasswordFor(profile).equalsIgnoreCase(password)
                || (account.getLoginPassword() != null && account.getLoginPassword().equals(password));
    }

    private String rolePasswordFor(AccessProfile profile) {
        if (profile instanceof AdminProfile) return "admin123";
        if (profile instanceof WorkshopProfile) return "workshop123";
        if (profile instanceof CustomerProfile) return CUSTOMER_DEFAULT_PASSWORD;
        if (profile instanceof InsuranceProfile) return "insurance123";
        if (profile instanceof PoliceProfile) return "police123";
        return "user123";
    }

    private void openCustomerSession(Customer customer) {
        currentProfile = accessProfiles.stream()
                .filter(profile -> profile instanceof CustomerProfile)
                .findFirst()
                .orElse(new CustomerProfile());
        currentUserId = "CUS-" + String.format("%03d", customer.getCustomerId());
        currentDisplayName = customer.getName();
        currentCustomerId = customer.getCustomerId();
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
        setStatus("Customer authenticated successfully. " + new CustomerUser(currentUserId, currentDisplayName).accessSystem());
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
        currentCustomerId = null;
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
        if (currentCustomerId != null) {
            return currentCustomerId;
        }
        return findCustomerIdByName(currentDisplayName);
    }

    private Integer findCustomerIdByName(String customerName) {
        return customerItems.stream()
                .filter(customer -> customer.getName().equalsIgnoreCase(customerName))
                .map(Customer::getCustomerId)
                .findFirst()
                .orElse(null);
    }

    private String normalizePhone(String value) {
        return value == null ? "" : value.replaceAll("[^0-9]", "");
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
