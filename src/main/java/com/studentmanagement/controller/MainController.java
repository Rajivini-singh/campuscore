package com.studentmanagement.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Main Controller managing the application shell, sidebar navigation,
 * and dynamic view swapping inside the center content area.
 */
public class MainController {

    @FXML
    private Button btnNavDashboard;
    @FXML
    private Button btnNavStudents;
    @FXML
    private Button btnNavMarks;
    @FXML
    private Button btnNavAttendance;
    @FXML
    private Button btnNavSettings;

    @FXML
    private Label lblHeaderSubtitle;
    @FXML
    private Label lblHeaderDate;

    @FXML
    private StackPane contentArea;

    private final Map<String, Parent> viewCache = new HashMap<>();
    private final Map<String, Object> controllerCache = new HashMap<>();

    @FXML
    public void initialize() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
        lblHeaderDate.setText(LocalDate.now().format(formatter));

        // Load default view: Dashboard
        showDashboardView();
    }

    @FXML
    public void handleNavDashboard() {
        showDashboardView();
    }

    @FXML
    public void handleNavStudents() {
        showStudentsView();
    }

    @FXML
    public void handleNavMarks() {
        showMarksView();
    }

    @FXML
    public void handleNavAttendance() {
        showAttendanceView();
    }

    @FXML
    public void handleNavSettings() {
        showSettingsView();
    }

    public void showDashboardView() {
        switchView("/fxml/dashboard-view.fxml", btnNavDashboard, "Executive Dashboard", true);
    }

    public void showStudentsView() {
        switchView("/fxml/students-view.fxml", btnNavStudents, "Student Directory & Profiles", false);
    }

    public void showMarksView() {
        switchView("/fxml/marks-view.fxml", btnNavMarks, "Academic Performance & Course Marks", false);
    }

    public void showAttendanceView() {
        switchView("/fxml/attendance-view.fxml", btnNavAttendance, "Student Attendance & Roll Call Logs", false);
    }

    public void showSettingsView() {
        switchView("/fxml/settings-view.fxml", btnNavSettings, "System Settings & Diagnostics", false);
    }

    private void switchView(String fxmlPath, Button activeBtn, String subtitle, boolean isDashboard) {
        try {
            Parent view = viewCache.get(fxmlPath);
            Object controller = controllerCache.get(fxmlPath);
            if (view == null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                view = loader.load();
                controller = loader.getController();

                if (controller instanceof DashboardController dashboardCtrl) {
                    dashboardCtrl.setMainController(this);
                }

                viewCache.put(fxmlPath, view);
                controllerCache.put(fxmlPath, controller);
            }

            if (controller instanceof DashboardController dashboardCtrl) {
                dashboardCtrl.refreshDashboardMetrics();
            } else if (controller instanceof StudentController studentCtrl) {
                studentCtrl.refreshStudentList();
            } else if (controller instanceof MarksController marksCtrl) {
                marksCtrl.refreshStudentSelector();
            } else if (controller instanceof AttendanceController attendanceCtrl) {
                attendanceCtrl.refresh();
            }

            contentArea.getChildren().setAll(view);
            lblHeaderSubtitle.setText(subtitle);
            setActiveNavButton(activeBtn);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveNavButton(Button activeButton) {
        Button[] buttons = {btnNavDashboard, btnNavStudents, btnNavMarks, btnNavAttendance, btnNavSettings};
        for (Button btn : buttons) {
            if (btn != null) {
                btn.getStyleClass().remove("nav-button-active");
            }
        }
        if (activeButton != null && !activeButton.getStyleClass().contains("nav-button-active")) {
            activeButton.getStyleClass().add("nav-button-active");
        }
    }
}
