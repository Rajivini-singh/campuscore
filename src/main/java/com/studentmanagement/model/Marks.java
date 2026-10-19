package com.studentmanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.studentmanagement.exception.ValidationException;

import java.util.Objects;

/**
 * Model representing evaluation marks recorded for a student in a specific course.
 * Encapsulates scoring validation, percentage calculation, and grade assignment.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Marks {

    private String id;
    private String studentId;
    private String subjectCode;
    private String subjectName;
    private String examType;
    private double score;
    private double maxScore;
    private String grade;
    private String status;

    /**
     * Default constructor for JSON deserialization frameworks.
     */
    public Marks() {
        this.maxScore = 100.0;
    }

    public Marks(String id, String studentId, String subjectCode, String subjectName, String examType, double score, double maxScore) {
        setId(id);
        setStudentId(studentId);
        setSubjectCode(subjectCode);
        setSubjectName(subjectName);
        setExamType(examType);
        setMaxScore(maxScore);
        setScore(score); // Validates against maxScore
    }

    public Marks(String studentId, String subjectCode, String subjectName, String examType, double score, double maxScore) {
        this(subjectCode + "-" + studentId, studentId, subjectCode, subjectName, examType, score, maxScore);
    }

    public Marks(String subjectCode, String subjectName, String examType, double score, double maxScore) {
        this("", subjectCode, subjectName, examType, score, maxScore);
    }

    public static String calculateGradeLetter(double percentage) {
        if (percentage >= 90.0) return "A+";
        if (percentage >= 80.0) return "A";
        if (percentage >= 75.0) return "B+";
        if (percentage >= 70.0) return "B";
        if (percentage >= 60.0) return "C";
        if (percentage >= 50.0) return "D";
        return "F";
    }

    private void recalculateGradeAndStatus() {
        double pct = getPercentage();
        this.grade = calculateGradeLetter(pct);
        this.status = pct >= 50.0 ? "Passed" : "Needs Retest";
    }

    // ==========================================
    // Encapsulation: Validated Getters & Setters
    // ==========================================

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id != null ? id.trim() : "";
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId != null ? studentId.trim() : "";
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        if (subjectCode == null || subjectCode.trim().isEmpty()) {
            throw new ValidationException("subjectCode", "Subject code cannot be empty.");
        }
        this.subjectCode = subjectCode.trim().toUpperCase();
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        if (subjectName == null || subjectName.trim().isEmpty()) {
            throw new ValidationException("subjectName", "Subject name cannot be empty.");
        }
        this.subjectName = subjectName.trim();
    }

    public String getExamType() {
        return examType;
    }

    public void setExamType(String examType) {
        this.examType = (examType != null && !examType.trim().isEmpty()) ? examType.trim() : "Final Exam";
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        if (score < 0) {
            throw new ValidationException("score", "Marks score cannot be negative: " + score);
        }
        if (this.maxScore > 0 && score > this.maxScore) {
            throw new ValidationException("score", "Marks score (" + score + ") cannot exceed maximum score (" + maxScore + ").");
        }
        this.score = score;
        recalculateGradeAndStatus();
    }

    public double getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(double maxScore) {
        if (maxScore <= 0) {
            throw new ValidationException("maxScore", "Maximum score must be greater than zero: " + maxScore);
        }
        if (this.score > maxScore) {
            throw new ValidationException("maxScore", "Maximum score cannot be less than current score: " + score);
        }
        this.maxScore = maxScore;
        recalculateGradeAndStatus();
    }

    public String getGrade() {
        return grade;
    }

    public String getStatus() {
        return status;
    }

    public double getPercentage() {
        return maxScore > 0 ? (score / maxScore) * 100.0 : 0.0;
    }

    @JsonIgnore
    public String getPercentageDisplay() {
        return String.format("%.1f%%", getPercentage());
    }

    @JsonIgnore
    public String getScoreDisplay() {
        return String.format("%.1f / %.0f", score, maxScore);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Marks marks = (Marks) o;
        return Objects.equals(studentId, marks.studentId) &&
               Objects.equals(subjectCode, marks.subjectCode) &&
               Objects.equals(examType, marks.examType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, subjectCode, examType);
    }

    @Override
    public String toString() {
        return subjectCode + " (" + subjectName + "): " + getScoreDisplay() + " [" + grade + "]";
    }
}
