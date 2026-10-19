package com.studentmanagement.controller;

import com.studentmanagement.exception.StudentManagementException;
import com.studentmanagement.model.Marks;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.MarksService;
import com.studentmanagement.service.ServiceRegistry;
import com.studentmanagement.service.StudentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

/**
 * Controller for the Marks & Academic Performance screen.
 * Delegates evaluation storage and calculations to MarksService.
 */
public class MarksController {

    @FXML
    private ComboBox<Student> cmbStudentSelector;
    @FXML
    private Label lblStudentName;
    @FXML
    private Label lblStudentProgram;
    @FXML
    private Label lblAverageScore;
    @FXML
    private Label lblAverageGrade;
    @FXML
    private Label lblTotalSubjects;
    @FXML
    private Label lblPassedSubjects;
    @FXML
    private Label lblEvaluationCount;

    @FXML
    private TableView<Marks> marksTable;
    @FXML
    private TableColumn<Marks, String> colSubjectCode;
    @FXML
    private TableColumn<Marks, String> colSubjectName;
    @FXML
    private TableColumn<Marks, String> colExamType;
    @FXML
    private TableColumn<Marks, String> colScore;
    @FXML
    private TableColumn<Marks, String> colPercentage;
    @FXML
    private TableColumn<Marks, String> colGrade;
    @FXML
    private TableColumn<Marks, String> colStatus;

    private final StudentService studentService = ServiceRegistry.getStudentService();
    private final MarksService marksService = ServiceRegistry.getMarksService();
    private final ObservableList<Marks> currentMarksList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Table Column bindings
        colSubjectCode.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSubjectCode()));
        colSubjectName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSubjectName()));
        colExamType.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getExamType()));
        colScore.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getScoreDisplay()));
        colPercentage.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPercentageDisplay()));
        colGrade.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getGrade()));
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus()));

        // Grade styling
        colGrade.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    badge.getStyleClass().add("status-badge");
                    if (item.startsWith("A")) {
                        badge.getStyleClass().add("grade-high");
                    } else if (item.startsWith("F") || item.startsWith("D")) {
                        badge.getStyleClass().add("grade-low");
                    } else {
                        badge.getStyleClass().add("status-late");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        // Outcome styling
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
                    if ("Passed".equalsIgnoreCase(item)) {
                        badge.getStyleClass().add("status-present");
                    } else {
                        badge.getStyleClass().add("status-absent");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        Label emptyMarksLabel = new Label("No marks evaluations recorded for this student. Click '+ Add Subject Mark' to enter scores.");
        emptyMarksLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");
        marksTable.setPlaceholder(emptyMarksLabel);

        marksTable.setItems(currentMarksList);

        // Populate student selector from StudentService
        refreshStudentSelector();

        cmbStudentSelector.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadMarksForStudent(newVal);
            }
        });

        // Double-click row to edit
        marksTable.setRowFactory(tv -> {
            TableRow<Marks> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    handleEditMark();
                }
            });
            return row;
        });
    }

    public void refreshStudentSelector() {
        Student currentSelected = cmbStudentSelector.getValue();
        List<Student> students = studentService.getAllStudents();
        cmbStudentSelector.setItems(FXCollections.observableArrayList(students));
        if (!students.isEmpty()) {
            Student toSelect = students.stream()
                    .filter(s -> currentSelected != null && s.getStudentId().equals(currentSelected.getStudentId()))
                    .findFirst()
                    .orElse(students.get(0));
            cmbStudentSelector.setValue(toSelect);
            loadMarksForStudent(toSelect);
        } else {
            cmbStudentSelector.setValue(null);
            currentMarksList.clear();
            lblStudentName.setText("No Registered Students");
            lblStudentProgram.setText("Please register students first in the Students tab");
            updateStatistics(null);
        }
    }

    private void loadMarksForStudent(Student student) {
        lblStudentName.setText(student.getFullName() + " (" + student.getStudentId() + ")");
        lblStudentProgram.setText(student.getDepartment() + " • " + student.getSemester());

        currentMarksList.setAll(marksService.getMarksForStudent(student.getStudentId()));
        updateStatistics(student.getStudentId());
    }

    private void updateStatistics(String studentId) {
        if (currentMarksList.isEmpty()) {
            lblAverageScore.setText("N/A");
            lblAverageGrade.setText("Grade: -");
            lblTotalSubjects.setText("0 Courses");
            lblPassedSubjects.setText("No evaluations recorded");
            lblEvaluationCount.setText("Showing 0 evaluations");
            return;
        }

        double avgPct = marksService.calculateAverageMarks(studentId);
        String grade = marksService.determineOverallGrade(avgPct);

        long passedCount = currentMarksList.stream()
                .filter(m -> "Passed".equalsIgnoreCase(m.getStatus()))
                .count();

        lblAverageScore.setText(String.format("%.1f%%", avgPct));
        lblAverageGrade.setText("Grade: " + grade);
        lblTotalSubjects.setText(currentMarksList.size() + " Courses");
        lblPassedSubjects.setText(passedCount + " of " + currentMarksList.size() + " assessments passed");
        lblEvaluationCount.setText("Showing " + currentMarksList.size() + " evaluations");
    }

    @FXML
    private void handleAddMark() {
        Student currentStudent = cmbStudentSelector.getValue();
        if (currentStudent == null) {
            showAlert(Alert.AlertType.INFORMATION, "No Student Selected", "Please select a student before adding marks.");
            return;
        }

        showMarksDialog(null, currentStudent.getStudentId());
    }

    @FXML
    private void handleEditMark() {
        Student currentStudent = cmbStudentSelector.getValue();
        Marks selected = marksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "No Selection", "Please select a subject mark from the table to update.");
            return;
        }

        showMarksDialog(selected, currentStudent != null ? currentStudent.getStudentId() : selected.getStudentId());
    }

    @FXML
    private void handleDeleteMark() {
        Student currentStudent = cmbStudentSelector.getValue();
        Marks selected = marksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "No Selection", "Please select a subject mark from the table to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete Subject Evaluation");
        confirm.setContentText("Are you sure you want to delete the evaluation for " + selected.getSubjectName() + " (" + selected.getSubjectCode() + ")?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                marksService.deleteMarks(selected.getStudentId(), selected.getSubjectCode());
                String studentId = currentStudent != null ? currentStudent.getStudentId() : selected.getStudentId();
                currentMarksList.setAll(marksService.getMarksForStudent(studentId));
                updateStatistics(studentId);
                marksTable.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Mark Deleted", "Subject evaluation for " + selected.getSubjectCode() + " was deleted successfully.");
            }
        });
    }

    private void showMarksDialog(Marks markToEdit, String studentId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/marks-dialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(markToEdit == null ? "Add Subject Mark" : "Update Subject Mark");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            if (marksTable.getScene() != null && marksTable.getScene().getWindow() != null) {
                dialogStage.initOwner(marksTable.getScene().getWindow());
            }

            Scene scene = new Scene(page);
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);

            MarksDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setSubjectMark(markToEdit);

            dialogStage.showAndWait();

            if (controller.isSaveClicked()) {
                Marks result = controller.getSubjectMark();
                result.setStudentId(studentId);
                try {
                    marksService.addMarks(result);
                    currentMarksList.setAll(marksService.getMarksForStudent(studentId));
                    updateStatistics(studentId);
                    marksTable.refresh();
                    showAlert(Alert.AlertType.INFORMATION, "Marks Saved", "Subject evaluation for " + result.getSubjectCode() + " (" + result.getExamType() + ") was saved successfully.");
                } catch (StudentManagementException ex) {
                    showAlert(Alert.AlertType.ERROR, "Scoring Error", ex.getMessage());
                }
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load marks dialog: " + e.getMessage());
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
