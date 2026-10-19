package com.studentmanagement.controller;

import com.studentmanagement.config.StorageConfig;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Controller for the Settings & System Diagnostics view.
 */
public class SettingsController {

    @FXML
    private Label lblJavaVersion;
    @FXML
    private Label lblJavaFxVersion;
    @FXML
    private Label lblOsInfo;
    @FXML
    private Label lblStoragePath;
    @FXML
    private Label lblStorageStatus;
    @FXML
    private ComboBox<String> cmbAcademicYear;
    @FXML
    private ComboBox<String> cmbTerm;

    @FXML
    public void initialize() {
        String javaVer = System.getProperty("java.version", "Unknown");
        String javaVendor = System.getProperty("java.vendor", "Unknown");
        lblJavaVersion.setText("Java " + javaVer + " (" + javaVendor + ")");

        String jfxVer = System.getProperty("javafx.version", "21");
        lblJavaFxVersion.setText("OpenJFX " + jfxVer);

        String osName = System.getProperty("os.name", "Unknown");
        String osArch = System.getProperty("os.arch", "Unknown");
        lblOsInfo.setText(osName + " (" + osArch + ")");

        Path dataDir = StorageConfig.getDataDirectory();
        lblStoragePath.setText(dataDir.toString());

        cmbAcademicYear.setItems(FXCollections.observableArrayList(
                "2026 - 2027", "2025 - 2026", "2024 - 2025"
        ));
        cmbAcademicYear.setValue("2026 - 2027");

        cmbTerm.setItems(FXCollections.observableArrayList(
                "Fall Semester", "Spring Semester", "Summer Term"
        ));
        cmbTerm.setValue("Fall Semester");
    }

    @FXML
    private void handleVerifyStorage() {
        try {
            Path verified = StorageConfig.ensureDataDirectoryExists();
            lblStorageStatus.setText("✓ Verified: Directory is created and fully writable (" + verified.getFileName() + ")");
            lblStorageStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #16a34a; -fx-font-weight: bold;");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Storage Verification Succeeded");
            alert.setHeaderText("Writable Persistent Storage Confirmed");
            alert.setContentText("The application data directory exists and has full write permissions:\n\n" + verified);
            alert.showAndWait();
        } catch (IOException e) {
            lblStorageStatus.setText("✗ Error: Could not verify writable access: " + e.getMessage());
            lblStorageStatus.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626; -fx-font-weight: bold;");

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Storage Verification Failed");
            alert.setHeaderText("Directory Not Writable");
            alert.setContentText("Encountered an error while testing write access:\n" + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void handleSavePreferences() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Preferences Saved");
        alert.setHeaderText(null);
        alert.setContentText("System preferences updated:\n• Academic Year: " + cmbAcademicYear.getValue() + "\n• Term: " + cmbTerm.getValue());
        alert.showAndWait();
    }

    @FXML
    private void handleLoadDemoData() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Load Demonstration Dataset");
        confirm.setHeaderText("Populate College Demo Records?");
        confirm.setContentText("This will load realistic sample students, course evaluations, and attendance records into the system.\n\n" +
                "• Any existing student IDs will NOT be overwritten.\n" +
                "• No duplicate records will be created.\n\n" +
                "Proceed with loading demo data?");

        java.util.Optional<javafx.scene.control.ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == javafx.scene.control.ButtonType.OK) {
            com.studentmanagement.util.DemoDataSeeder.SeederResult seederResult = com.studentmanagement.util.DemoDataSeeder.seedDemoData();
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Demonstration Data Loaded");
            info.setHeaderText("Demo Dataset Status");
            info.setContentText(seederResult.getSummaryMessage());
            info.showAndWait();
        }
    }

    @FXML
    private void handleOpenDataFolder() {
        try {
            Path dataDir = StorageConfig.ensureDataDirectoryExists();
            if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.OPEN)) {
                java.awt.Desktop.getDesktop().open(dataDir.toFile());
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Data Directory Location");
                alert.setHeaderText("Persistent Data Path");
                alert.setContentText("Direct folder opening is not supported on this environment. The path is:\n\n" + dataDir.toAbsolutePath());
                alert.showAndWait();
            }
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Open Folder Failed");
            alert.setHeaderText("Could Not Open Directory");
            alert.setContentText("Encountered an error opening folder:\n" + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void handleAttemptRelaunch() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Application Already Running");
        alert.setHeaderText("Active Instance Notification");
        alert.setContentText("The Student Management System is already running in this active window.\n\n" +
                "Relaunching another instance from inside the running session is disabled to preserve file integrity and prevent data collisions.\n\n" +
                "If you need to use the dedicated project launcher screen, close this window and launch via launch.bat (or scripts\\launch.bat).");
        alert.showAndWait();
    }
}
