package com.studentmanagement.controller;

import com.studentmanagement.model.Marks;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the Add/Edit Subject Mark modal dialog.
 */
public class MarksDialogController {

    @FXML
    private Label lblDialogTitle;
    @FXML
    private Label lblDialogSubtitle;
    @FXML
    private Label lblValidationMessage;

    @FXML
    private TextField txtSubjectCode;
    @FXML
    private TextField txtSubjectName;
    @FXML
    private ComboBox<String> cmbExamType;
    @FXML
    private TextField txtScore;
    @FXML
    private TextField txtMaxScore;

    private Stage dialogStage;
    private Marks subjectMark;
    private boolean saveClicked = false;
    private boolean editMode = false;

    @FXML
    public void initialize() {
        cmbExamType.setItems(FXCollections.observableArrayList(
                "Midterm Exam",
                "Final Exam",
                "Assignment",
                "Lab Assessment",
                "Quiz / Test",
                "Project Presentation"
        ));
        cmbExamType.setValue("Final Exam");
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setSubjectMark(Marks mark) {
        this.subjectMark = mark;
        if (mark != null) {
            editMode = true;
            lblDialogTitle.setText("Update Subject Mark");
            lblDialogSubtitle.setText("Modify score or assessment details for " + mark.getSubjectCode());
            txtSubjectCode.setText(mark.getSubjectCode());
            txtSubjectCode.setDisable(true);
            txtSubjectName.setText(mark.getSubjectName());
            cmbExamType.setValue(mark.getExamType());
            txtScore.setText(String.valueOf(mark.getScore()));
            txtMaxScore.setText(String.valueOf(mark.getMaxScore()));
        } else {
            editMode = false;
            lblDialogTitle.setText("Add Subject Mark");
            lblDialogSubtitle.setText("Record evaluation score for student course assessment");
            txtSubjectCode.setDisable(false);
        }
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    public Marks getSubjectMark() {
        return subjectMark;
    }

    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        try {
            double score = Double.parseDouble(txtScore.getText().trim());
            double maxScore = Double.parseDouble(txtMaxScore.getText().trim());

            if (editMode && subjectMark != null) {
                subjectMark.setSubjectName(txtSubjectName.getText().trim());
                subjectMark.setExamType(cmbExamType.getValue());
                subjectMark.setMaxScore(maxScore);
                subjectMark.setScore(score);
            } else {
                subjectMark = new Marks(
                        txtSubjectCode.getText().trim(),
                        txtSubjectName.getText().trim(),
                        cmbExamType.getValue(),
                        score,
                        maxScore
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

        if (txtSubjectCode.getText() == null || txtSubjectCode.getText().trim().isEmpty()) {
            errorMessage.append("• Subject code is required.\n");
        }
        if (txtSubjectName.getText() == null || txtSubjectName.getText().trim().isEmpty()) {
            errorMessage.append("• Subject name is required.\n");
        }
        if (cmbExamType.getValue() == null) {
            errorMessage.append("• Please select an exam type.\n");
        }

        double parsedScore = -1;
        double parsedMax = -1;

        try {
            parsedScore = Double.parseDouble(txtScore.getText().trim());
            if (parsedScore < 0) {
                errorMessage.append("• Score cannot be negative.\n");
            }
        } catch (Exception e) {
            errorMessage.append("• Score must be a valid number.\n");
        }

        try {
            parsedMax = Double.parseDouble(txtMaxScore.getText().trim());
            if (parsedMax <= 0) {
                errorMessage.append("• Maximum score must be greater than 0.\n");
            }
        } catch (Exception e) {
            errorMessage.append("• Maximum score must be a valid number.\n");
        }

        if (parsedScore > 0 && parsedMax > 0 && parsedScore > parsedMax) {
            errorMessage.append("• Score obtained cannot exceed maximum score.\n");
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
