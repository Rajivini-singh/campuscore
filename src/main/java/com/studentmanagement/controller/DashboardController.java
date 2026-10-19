package com.studentmanagement.controller;

import com.studentmanagement.model.Student;
import com.studentmanagement.service.AttendanceService;
import com.studentmanagement.service.MarksService;
import com.studentmanagement.service.ServiceRegistry;
import com.studentmanagement.service.StudentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

/**
 * Controller for the Executive Dashboard view.
 * Displays institutional metrics backed by business logic services.
 */
public class DashboardController {

    @FXML
    private Label lblTotalStudents;
    @FXML
    private Label lblTotalTeachers;
    @FXML
    private Label lblAvgMarks;
    @FXML
    private Label lblAttendanceRate;

    @FXML
    private TableView<Student> recentStudentsTable;
    @FXML
    private TableColumn<Student, String> colRecentId;
    @FXML
    private TableColumn<Student, String> colRecentName;
    @FXML
    private TableColumn<Student, String> colRecentDept;
    @FXML
    private TableColumn<Student, String> colRecentSemester;
    @FXML
    private TableColumn<Student, String> colRecentStatus;

    @FXML
    private Button btnViewAllStudents;

    private MainController mainController;

    private final StudentService studentService = ServiceRegistry.getStudentService();
    private final MarksService marksService = ServiceRegistry.getMarksService();
    private final AttendanceService attendanceService = ServiceRegistry.getAttendanceService();

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    public void initialize() {
        refreshDashboardMetrics();

        // Configure table columns
        colRecentId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStudentId()));
        colRecentName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFullName()));
        colRecentDept.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDepartment()));
        colRecentSemester.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSemester()));
        colRecentStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        // Status badge cell styling
        colRecentStatus.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    Label badge = new Label(item);
                    badge.getStyleClass().add("status-badge");
                    if ("Active".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("status-active");
                    } else if ("On Leave".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("status-late");
                    } else {
                        badge.getStyleClass().add("status-excused");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        Label emptyRecentLabel = new Label("No recent student records found. Add students in Student Management.");
        emptyRecentLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");
        recentStudentsTable.setPlaceholder(emptyRecentLabel);

        refreshDashboardMetrics();

        if (btnViewAllStudents != null) {
            btnViewAllStudents.setOnAction(event -> {
                if (mainController != null) {
                    mainController.showStudentsView();
                }
            });
        }
    }

    public void refreshDashboardMetrics() {
        int totalStudents = studentService.getTotalStudentCount();
        if (lblTotalStudents != null) {
            lblTotalStudents.setText(String.format("%,d", totalStudents));
        }
        if (lblTotalTeachers != null) {
            lblTotalTeachers.setText("12");
        }

        if (lblAvgMarks != null) {
            double avgMarks = marksService.calculateInstitutionalAverage();
            if (avgMarks <= 0.0) {
                lblAvgMarks.setText("N/A");
            } else {
                lblAvgMarks.setText(String.format("%.1f%%", avgMarks));
            }
        }

        if (lblAttendanceRate != null) {
            double attRate = attendanceService.calculateOverallAttendancePercentage();
            lblAttendanceRate.setText(String.format("%.1f%%", attRate));
        }

        if (recentStudentsTable != null) {
            List<Student> allStudents = studentService.getAllStudents();
            ObservableList<Student> recentList = FXCollections.observableArrayList();
            for (int i = 0; i < Math.min(5, allStudents.size()); i++) {
                recentList.add(allStudents.get(i));
            }
            recentStudentsTable.setItems(recentList);
        }
    }
}
