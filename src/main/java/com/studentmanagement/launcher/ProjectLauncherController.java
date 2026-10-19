package com.studentmanagement.launcher;

import com.studentmanagement.Main;
import com.studentmanagement.config.StorageConfig;
import com.studentmanagement.util.AppLock;
import com.studentmanagement.util.DemoDataSeeder;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Controller for the standalone Project Launcher screen.
 * Handles system pre-flight checks, single-instance verification,
 * and launches the primary Student Management System application.
 */
public class ProjectLauncherController {

    @FXML
    private Label lblJavaStatusIcon;
    @FXML
    private Label lblJavaVersion;
    @FXML
    private Label lblJavaFxStatusIcon;
    @FXML
    private Label lblJavaFxVersion;
    @FXML
    private Label lblStorageStatusIcon;
    @FXML
    private Label lblStoragePath;
    @FXML
    private Label lblInstanceStatusIcon;
    @FXML
    private Label lblInstanceStatus;

    @FXML
    private Button btnLaunchApp;
    @FXML
    private Label lblLaunchFeedback;

    @FXML
    private Button btnSeedDemo;
    @FXML
    private Button btnVerifyStorage;

    @FXML
    public void initialize() {
        runPreflightChecks();
    }

    public void runPreflightChecks() {
        // 1. Java Version check
        String javaVer = System.getProperty("java.version", "Unknown");
        String javaVendor = System.getProperty("java.vendor", "Unknown");
        lblJavaVersion.setText("Java Runtime: " + javaVer + " (" + javaVendor + ")");
        boolean isJava21 = javaVer.startsWith("21");
        if (isJava21) {
            lblJavaStatusIcon.setText("✔");
            lblJavaStatusIcon.setStyle("-fx-font-weight: bold; -fx-text-fill: #22c55e;");
        } else {
            lblJavaStatusIcon.setText("⚠");
            lblJavaStatusIcon.setStyle("-fx-font-weight: bold; -fx-text-fill: #eab308;");
        }

        // 2. JavaFX Version check
        String jfxVer = System.getProperty("javafx.version", "21");
        lblJavaFxVersion.setText("JavaFX GUI Framework: OpenJFX " + jfxVer);
        lblJavaFxStatusIcon.setText("✔");
        lblJavaFxStatusIcon.setStyle("-fx-font-weight: bold; -fx-text-fill: #22c55e;");

        // 3. Storage Writable check
        try {
            Path verified = StorageConfig.ensureDataDirectoryExists();
            lblStoragePath.setText("Persistent Storage: " + verified.toString());
            lblStorageStatusIcon.setText("✔");
            lblStorageStatusIcon.setStyle("-fx-font-weight: bold; -fx-text-fill: #22c55e;");
        } catch (IOException e) {
            lblStoragePath.setText("Persistent Storage: Access Error (" + e.getMessage() + ")");
            lblStorageStatusIcon.setText("✗");
            lblStorageStatusIcon.setStyle("-fx-font-weight: bold; -fx-text-fill: #ef4444;");
        }

        // 4. Single-instance check
        if (AppLock.isInstanceRunning()) {
            lblInstanceStatus.setText("Instance Status: Running (Another instance active)");
            lblInstanceStatusIcon.setText("⚠");
            lblInstanceStatusIcon.setStyle("-fx-font-weight: bold; -fx-text-fill: #eab308;");
            lblLaunchFeedback.setText("An instance is already active. Only one instance allowed.");
            lblLaunchFeedback.setStyle("-fx-font-size: 11px; -fx-text-fill: #eab308;");
        } else {
            lblInstanceStatus.setText("Instance Status: Standby (Ready to launch)");
            lblInstanceStatusIcon.setText("✔");
            lblInstanceStatusIcon.setStyle("-fx-font-weight: bold; -fx-text-fill: #22c55e;");
            lblLaunchFeedback.setText("Ready to initialize desktop workstation");
            lblLaunchFeedback.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");
        }
    }

    @FXML
    public void handleLaunchApplication() {
        // Enforce single-instance: do not launch second instance if already running
        if (AppLock.isInstanceRunning()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Application Already Running");
            alert.setHeaderText("Single Instance Constraint");
            alert.setContentText("An instance of Student Management System is already running.\n\n" +
                    "To prevent data file contention and maintain persistence integrity, only one instance can run at a time.\n\n" +
                    "Please switch to the currently active application window.");
            alert.showAndWait();
            runPreflightChecks();
            return;
        }

        // Validate essential application FXML resources exist
        URL mainLayoutResource = getClass().getResource("/fxml/main-layout.fxml");
        if (mainLayoutResource == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Resource Error");
            alert.setHeaderText("Missing Application Resources");
            alert.setContentText("Failed to locate '/fxml/main-layout.fxml'. Ensure the application package and resources are properly built.");
            alert.showAndWait();
            return;
        }

        try {
            lblLaunchFeedback.setText("Launching Student Management System...");
            lblLaunchFeedback.setStyle("-fx-font-size: 11px; -fx-text-fill: #22c55e;");

            Stage appStage = new Stage();
            Main app = new Main();
            app.start(appStage);

            // Close the launcher window once main app launches successfully
            if (btnLaunchApp.getScene() != null && btnLaunchApp.getScene().getWindow() != null) {
                Stage launcherStage = (Stage) btnLaunchApp.getScene().getWindow();
                launcherStage.close();
            }
        } catch (Exception ex) {
            lblLaunchFeedback.setText("Launch failed: " + ex.getMessage());
            lblLaunchFeedback.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef4444;");

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Launch Error");
            alert.setHeaderText("Failed to Start Application");
            alert.setContentText("Encountered an exception while launching the application:\n\n" + ex.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void handleSeedDemoData() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Load Demonstration Dataset");
        confirm.setHeaderText("Populate College Demo Records?");
        confirm.setContentText("This will load realistic sample students, course evaluations, and attendance records into the system.\n\n" +
                "• Any existing student IDs will NOT be overwritten.\n" +
                "• No duplicate records will be created.\n\n" +
                "Proceed with loading demo data?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            DemoDataSeeder.SeederResult seederResult = DemoDataSeeder.seedDemoData();
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Demonstration Data Loaded");
            info.setHeaderText("Demo Dataset Status");
            info.setContentText(seederResult.getSummaryMessage());
            info.showAndWait();
        }
    }

    @FXML
    private void handleVerifyStorage() {
        try {
            Path verified = StorageConfig.ensureDataDirectoryExists();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Storage Verification");
            alert.setHeaderText("Persistent Storage Writable");
            alert.setContentText("Data directory verified and fully writable:\n\n" + verified);
            alert.showAndWait();
            runPreflightChecks();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Storage Error");
            alert.setHeaderText("Storage Verification Failed");
            alert.setContentText("Could not access data directory:\n\n" + e.getMessage());
            alert.showAndWait();
        }
    }
}
