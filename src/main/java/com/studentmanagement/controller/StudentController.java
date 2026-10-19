package com.studentmanagement.controller;

import com.studentmanagement.exception.StudentManagementException;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.ServiceRegistry;
import com.studentmanagement.service.StudentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Student Management screen.
 * Delegates all domain persistence and business operations to StudentService.
 */
public class StudentController {

    @FXML
    private Label lblStudentCountBadge;
    @FXML
    private TextField txtSearch;
    @FXML
    private ComboBox<String> cmbDeptFilter;
    @FXML
    private TableView<Student> studentsTable;
    @FXML
    private TableColumn<Student, String> colStudentId;
    @FXML
    private TableColumn<Student, String> colFullName;
    @FXML
    private TableColumn<Student, String> colEmail;
    @FXML
    private TableColumn<Student, String> colDepartment;
    @FXML
    private TableColumn<Student, String> colSemester;
    @FXML
    private TableColumn<Student, String> colEnrollmentDate;
    @FXML
    private TableColumn<Student, String> colStatus;
    @FXML
    private Label lblTableStatus;

    private final StudentService studentService = ServiceRegistry.getStudentService();
    private final ObservableList<Student> masterStudentList = FXCollections.observableArrayList();
    private FilteredList<Student> filteredStudentList;

    @FXML
    public void initialize() {
        refreshStudentList();
        filteredStudentList = new FilteredList<>(masterStudentList, p -> true);

        // Bind columns
        colStudentId.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStudentId()));
        colFullName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFullName()));
        colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));
        colDepartment.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDepartment()));
        colSemester.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSemester()));
        colEnrollmentDate.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getEnrollmentDate() != null ? cellData.getValue().getEnrollmentDate().toString() : ""));
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));

        // Styled Status Badge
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

        Label emptyLabel = new Label("No students registered. Click '+ Add Student' above to register a new student.");
        emptyLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");
        studentsTable.setPlaceholder(emptyLabel);

        studentsTable.setItems(filteredStudentList);

        // Department filter dropdown
        ObservableList<String> depts = FXCollections.observableArrayList(
                "All Departments",
                "Computer Science",
                "Electrical Engineering",
                "Mechanical Engineering",
                "Civil Engineering",
                "Business Administration",
                "Information Technology"
        );
        cmbDeptFilter.setItems(depts);
        cmbDeptFilter.setValue("All Departments");

        // Dynamic search & filter listeners
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> applyFilter());
        cmbDeptFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter());

        // Row double-click to edit
        studentsTable.setRowFactory(tv -> {
            TableRow<Student> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    handleEditStudent();
                }
            });
            return row;
        });

        updateStatusCounts();
    }

    public void refreshStudentList() {
        masterStudentList.setAll(studentService.getAllStudents());
        updateStatusCounts();
    }

    private void applyFilter() {
        String searchText = txtSearch.getText() != null ? txtSearch.getText().trim().toLowerCase() : "";
        String selectedDept = cmbDeptFilter.getValue();

        filteredStudentList.setPredicate(student -> {
            boolean matchesSearch = searchText.isEmpty()
                    || student.getFullName().toLowerCase().contains(searchText)
                    || student.getStudentId().toLowerCase().contains(searchText)
                    || student.getEmail().toLowerCase().contains(searchText)
                    || student.getDepartment().toLowerCase().contains(searchText);

            boolean matchesDept = selectedDept == null
                    || "All Departments".equals(selectedDept)
                    || student.getDepartment().equalsIgnoreCase(selectedDept);

            return matchesSearch && matchesDept;
        });

        updateStatusCounts();
    }

    private void updateStatusCounts() {
        int visibleCount = filteredStudentList != null ? filteredStudentList.size() : masterStudentList.size();
        int totalCount = studentService.getTotalStudentCount();
        lblStudentCountBadge.setText(totalCount + " Students");
        lblTableStatus.setText("Showing " + visibleCount + " of " + totalCount + " students");
    }

    @FXML
    private void handleResetFilter() {
        txtSearch.clear();
        cmbDeptFilter.setValue("All Departments");
    }

    @FXML
    private void handleAddStudent() {
        showStudentDialog(null);
    }

    @FXML
    private void handleEditStudent() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "No Selection", "Please select a student from the table to edit.");
            return;
        }

        showStudentDialog(selected);
    }

    @FXML
    private void handleDeleteStudent() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "No Selection", "Please select a student from the table to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete Student Record");
        confirm.setContentText("Are you sure you want to delete student: " + selected.getFullName() + " (" + selected.getStudentId() + ")?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    studentService.deleteStudent(selected.getStudentId());
                    ServiceRegistry.getMarksService().deleteAllMarksForStudent(selected.getStudentId());
                    ServiceRegistry.getAttendanceService().deleteAllAttendanceForStudent(selected.getStudentId());
                    refreshStudentList();
                    updateStatusCounts();
                    showAlert(Alert.AlertType.INFORMATION, "Student Deleted", "Student '" + selected.getFullName() + "' (" + selected.getStudentId() + ") was deleted successfully.");
                } catch (StudentManagementException ex) {
                    showAlert(Alert.AlertType.ERROR, "Deletion Failed", ex.getMessage());
                }
            }
        });
    }

    private void showStudentDialog(Student studentToEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/student-dialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(studentToEdit == null ? "Add Student" : "Edit Student");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            if (studentsTable.getScene() != null && studentsTable.getScene().getWindow() != null) {
                dialogStage.initOwner(studentsTable.getScene().getWindow());
            }

            Scene scene = new Scene(page);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);

            StudentDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setStudent(studentToEdit);

            dialogStage.showAndWait();

            if (controller.isSaveClicked()) {
                Student candidate = controller.getStudent();
                try {
                    if (studentToEdit == null) {
                        studentService.addStudent(candidate);
                        showAlert(Alert.AlertType.INFORMATION, "Student Added", "Student profile for '" + candidate.getFullName() + "' (" + candidate.getStudentId() + ") was registered successfully.");
                    } else {
                        studentService.updateStudent(candidate);
                        showAlert(Alert.AlertType.INFORMATION, "Student Updated", "Student profile for '" + candidate.getFullName() + "' was updated successfully.");
                    }
                    refreshStudentList();
                    updateStatusCounts();
                    studentsTable.refresh();
                } catch (StudentManagementException ex) {
                    showAlert(Alert.AlertType.ERROR, "Operation Error", ex.getMessage());
                }
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load student dialog: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
