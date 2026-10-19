package com.studentmanagement.controller;

import com.studentmanagement.model.Attendance;
import com.studentmanagement.model.AttendanceEntry;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.AttendanceService;
import com.studentmanagement.service.ServiceRegistry;
import com.studentmanagement.service.StudentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for the Student Attendance tracking screen.
 * Delegates roll-call persistence and percentage calculations to AttendanceService.
 */
public class AttendanceController {

    @FXML
    private DatePicker attendanceDatePicker;
    @FXML
    private ComboBox<String> cmbStatusFilter;

    @FXML
    private Label lblAttendancePercentage;
    @FXML
    private ProgressBar progressAttendance;
    @FXML
    private Label lblPresentCount;
    @FXML
    private Label lblAbsentCount;
    @FXML
    private Label lblLateExcusedCount;
    @FXML
    private Label lblRosterCount;

    @FXML
    private TableView<Attendance> attendanceTable;
    @FXML
    private TableColumn<Attendance, String> colStudentId;
    @FXML
    private TableColumn<Attendance, String> colStudentName;
    @FXML
    private TableColumn<Attendance, String> colDepartment;
    @FXML
    private TableColumn<Attendance, String> colDate;
    @FXML
    private TableColumn<Attendance, String> colStatus;
    @FXML
    private TableColumn<Attendance, String> colRemarks;

    private final StudentService studentService = ServiceRegistry.getStudentService();
    private final AttendanceService attendanceService = ServiceRegistry.getAttendanceService();
    private final ObservableList<Attendance> masterAttendanceList = FXCollections.observableArrayList();
    private FilteredList<Attendance> filteredAttendanceList;

    @FXML
    public void initialize() {
        attendanceDatePicker.setValue(LocalDate.now());

        filteredAttendanceList = new FilteredList<>(masterAttendanceList, p -> true);
        loadAttendanceForDate(LocalDate.now());

        // Bind columns
        colStudentId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStudentId()));
        colStudentName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStudentName()));
        colDepartment.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDepartment()));
        colDate.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDate() != null ? cell.getValue().getDate().toString() : ""));
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));
        colRemarks.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRemarks()));

        // Status badge styling
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    badge.getStyleClass().add("status-badge");
                    if ("Present".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("status-present");
                    } else if ("Absent".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("status-absent");
                    } else if ("Late".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("status-late");
                    } else {
                        badge.getStyleClass().add("status-excused");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        Label emptyAttendanceLabel = new Label("No attendance recorded for this date. Click '✓ Mark All Present' to record session.");
        emptyAttendanceLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");
        attendanceTable.setPlaceholder(emptyAttendanceLabel);

        attendanceTable.setItems(filteredAttendanceList);

        // Setup filter
        ObservableList<String> statuses = FXCollections.observableArrayList(
                "All Statuses", "Present", "Absent", "Late", "Excused"
        );
        cmbStatusFilter.setItems(statuses);
        cmbStatusFilter.setValue("All Statuses");

        cmbStatusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter());

        attendanceDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadAttendanceForDate(newVal);
            }
        });

        // Double-click row cycles status
        attendanceTable.setRowFactory(tv -> {
            TableRow<Attendance> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    cycleEntryStatus(row.getItem());
                }
            });
            return row;
        });

        updateMetrics();
    }

    public void refresh() {
        LocalDate date = attendanceDatePicker.getValue() != null ? attendanceDatePicker.getValue() : LocalDate.now();
        loadAttendanceForDate(date);
    }

    public void loadAttendanceForDate(LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        List<Attendance> list = attendanceService.getAttendanceForDate(date);
        masterAttendanceList.setAll(list);
        updateMetrics();
    }

    private void applyFilter() {
        String filter = cmbStatusFilter.getValue();
        filteredAttendanceList.setPredicate(entry -> {
            if (filter == null || "All Statuses".equalsIgnoreCase(filter)) {
                return true;
            }
            return filter.equalsIgnoreCase(entry.getStatus());
        });
        lblRosterCount.setText("Showing " + filteredAttendanceList.size() + " of " + masterAttendanceList.size() + " records");
    }

    private void updateMetrics() {
        if (masterAttendanceList.isEmpty()) {
            lblAttendancePercentage.setText("0.0%");
            progressAttendance.setProgress(0);
            lblPresentCount.setText("0 Students");
            lblAbsentCount.setText("0 Students");
            lblLateExcusedCount.setText("0 Students");
            lblRosterCount.setText("Showing 0 records");
            return;
        }

        int present = 0;
        int absent = 0;
        int lateExcused = 0;

        for (Attendance entry : masterAttendanceList) {
            String s = entry.getStatus();
            if ("Present".equalsIgnoreCase(s)) {
                present++;
            } else if ("Absent".equalsIgnoreCase(s)) {
                absent++;
            } else {
                lateExcused++;
            }
        }

        double rate = ((double) present + 0.5 * lateExcused) / masterAttendanceList.size();
        double pct = rate * 100.0;

        lblAttendancePercentage.setText(String.format("%.1f%%", pct));
        progressAttendance.setProgress(Math.max(0.0, Math.min(1.0, rate)));
        lblPresentCount.setText(present + " Students");
        lblAbsentCount.setText(absent + " Student" + (absent == 1 ? "" : "s"));
        int visibleCount = filteredAttendanceList != null ? filteredAttendanceList.size() : masterAttendanceList.size();
        lblRosterCount.setText("Showing " + visibleCount + " of " + masterAttendanceList.size() + " records");
    }

    @FXML
    private void handleMarkAllPresent() {
        LocalDate currentDate = attendanceDatePicker.getValue() != null ? attendanceDatePicker.getValue() : LocalDate.now();
        List<Student> students = studentService.getAllStudents();
        if (students.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("No Students");
            alert.setHeaderText("No Enrolled Students");
            alert.setContentText("Please add students in Student Management before recording attendance.");
            alert.showAndWait();
            return;
        }
        attendanceService.markAllPresent(currentDate, students);
        loadAttendanceForDate(currentDate);
        Alert success = new Alert(Alert.AlertType.INFORMATION);
        success.setTitle("Roll Call Recorded");
        success.setHeaderText(null);
        success.setContentText("All " + students.size() + " enrolled students marked 'Present' for " + currentDate + ".");
        success.showAndWait();
    }

    @FXML
    private void handleCycleStatus() {
        Attendance selected = attendanceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("No Selection");
            alert.setHeaderText(null);
            alert.setContentText("Please select a student from the table to toggle their attendance status.");
            alert.showAndWait();
            return;
        }
        cycleEntryStatus(selected);
    }

    private void cycleEntryStatus(Attendance entry) {
        String current = entry.getStatus();
        if ("Present".equalsIgnoreCase(current)) {
            entry.setStatus("Absent");
            entry.setRemarks("Marked absent");
        } else if ("Absent".equalsIgnoreCase(current)) {
            entry.setStatus("Late");
            entry.setRemarks("Arrived late to lecture");
        } else if ("Late".equalsIgnoreCase(current)) {
            entry.setStatus("Excused");
            entry.setRemarks("Authorized campus absence");
        } else {
            entry.setStatus("Present");
            entry.setRemarks("On time");
        }
        attendanceService.recordAttendance(entry);
        attendanceTable.refresh();
        updateMetrics();
    }
}
