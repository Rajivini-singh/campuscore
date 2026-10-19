package com.studentmanagement.controller;

import com.studentmanagement.model.Student;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the Add/Edit Student modal dialog.
 */
public class StudentDialogController {

    @FXML
    private Label lblDialogTitle;
    @FXML
    private Label lblDialogSubtitle;
    @FXML
    private Label lblValidationMessage;

    @FXML
    private TextField txtStudentId;
    @FXML
    private TextField txtFirstName;
    @FXML
    private TextField txtLastName;
    @FXML
    private TextField txtEmail;
    @FXML
    private ComboBox<String> cmbDepartment;
    @FXML
    private ComboBox<String> cmbSemester;
    @FXML
    private ComboBox<String> cmbStatus;

    private Stage dialogStage;
    private Student student;
    private boolean saveClicked = false;
    private boolean editMode = false;

    @FXML
    public void initialize() {
        cmbDepartment.setItems(FXCollections.observableArrayList(
                "Computer Science",
                "Electrical Engineering",
                "Mechanical Engineering",
                "Civil Engineering",
                "Business Administration",
                "Information Technology"
        ));

        cmbSemester.setItems(FXCollections.observableArrayList(
                "Semester 1", "Semester 2", "Semester 3", "Semester 4",
                "Semester 5", "Semester 6", "Semester 7", "Semester 8"
        ));

        cmbStatus.setItems(FXCollections.observableArrayList(
                "Active", "On Leave", "Graduating", "Suspended"
        ));
        cmbStatus.setValue("Active");
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            editMode = true;
            lblDialogTitle.setText("Edit Student Details");
            lblDialogSubtitle.setText("Update the profile information for " + student.getFullName());
            txtStudentId.setText(student.getStudentId());
            txtStudentId.setDisable(true); // Don't change ID when editing
            txtFirstName.setText(student.getFirstName());
            txtLastName.setText(student.getLastName());
            txtEmail.setText(student.getEmail());
            cmbDepartment.setValue(student.getDepartment());
            cmbSemester.setValue(student.getSemester());
            cmbStatus.setValue(student.getStatus());
        } else {
            editMode = false;
            lblDialogTitle.setText("Add New Student");
            lblDialogSubtitle.setText("Fill in the student details below. All fields marked with * are required.");
            txtStudentId.setDisable(false);
        }
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    public Student getStudent() {
        return student;
    }

    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        try {
            if (editMode && student != null) {
                student.setFirstName(txtFirstName.getText().trim());
                student.setLastName(txtLastName.getText().trim());
                student.setEmail(txtEmail.getText().trim());
                student.setDepartment(cmbDepartment.getValue());
                student.setSemester(cmbSemester.getValue());
                student.setStatus(cmbStatus.getValue());
            } else {
                student = new Student(
                        txtStudentId.getText().trim(),
                        txtFirstName.getText().trim(),
                        txtLastName.getText().trim(),
                        txtEmail.getText().trim(),
                        cmbDepartment.getValue(),
                        cmbSemester.getValue(),
                        java.time.LocalDate.now(),
                        cmbStatus.getValue()
                );
            }
            saveClicked = true;
            dialogStage.close();
        } catch (com.studentmanagement.exception.ValidationException ve) {
            lblValidationMessage.setText("• " + ve.getMessage());
            lblValidationMessage.setVisible(true);
            lblValidationMessage.setManaged(true);
        }
    }

    @FXML
    private void handleCancel() {
        saveClicked = false;
        dialogStage.close();
    }

    private boolean validateInput() {
        StringBuilder errorMessage = new StringBuilder();

        if (txtStudentId.getText() == null || txtStudentId.getText().trim().isEmpty()) {
            errorMessage.append("• Student ID is required.\n");
        }
        if (txtFirstName.getText() == null || txtFirstName.getText().trim().isEmpty()) {
            errorMessage.append("• First name is required.\n");
        }
        if (txtLastName.getText() == null || txtLastName.getText().trim().isEmpty()) {
            errorMessage.append("• Last name is required.\n");
        }
        if (txtEmail.getText() == null || txtEmail.getText().trim().isEmpty() || !txtEmail.getText().contains("@")) {
            errorMessage.append("• Valid email address is required.\n");
        }
        if (cmbDepartment.getValue() == null) {
            errorMessage.append("• Please select a department.\n");
        }
        if (cmbSemester.getValue() == null) {
            errorMessage.append("• Please select a semester.\n");
        }

        if (errorMessage.length() > 0) {
            lblValidationMessage.setText(errorMessage.toString().trim());
            lblValidationMessage.setVisible(true);
            lblValidationMessage.setManaged(true);
            return false;
        }

        lblValidationMessage.setVisible(false);
        lblValidationMessage.setManaged(false);
        return true;
    }
}
