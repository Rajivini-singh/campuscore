package com.studentmanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.studentmanagement.exception.ValidationException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Set;

/**
 * Model representing a daily attendance record for a student.
 * Encapsulates status constraints and date management.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Attendance {

    private static final Set<String> VALID_STATUSES = Set.of("PRESENT", "ABSENT", "LATE", "EXCUSED");

    private String id;
    private String studentId;
    private String studentName;
    private String department;
    private LocalDate date;
    private String status;
    private String remarks;

    /**
     * Default constructor for JSON deserialization frameworks.
     */
    public Attendance() {
        this.date = LocalDate.now();
        this.status = "Present";
        this.remarks = "";
    }

    public Attendance(String id, String studentId, String studentName, String department, LocalDate date, String status, String remarks) {
        this.id = id != null ? id.trim() : (studentId + "-" + date);
        setStudentId(studentId);
        this.studentName = studentName != null ? studentName.trim() : "";
        this.department = department != null ? department.trim() : "";
        setDate(date);
        setStatus(status);
        setRemarks(remarks);
    }

    public Attendance(String studentId, String studentName, String department, LocalDate date, String status, String remarks) {
        this(studentId + "-" + date, studentId, studentName, department, date, status, remarks);
    }

    public Attendance(String studentId, LocalDate date, String status) {
        this(studentId + "-" + date, studentId, "", "", date, status, "");
    }

    // ==========================================
    // Encapsulation & Validations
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
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new ValidationException("studentId", "Student ID cannot be empty.");
        }
        this.studentId = studentId.trim();
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName != null ? studentName.trim() : "";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department != null ? department.trim() : "";
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new ValidationException("date", "Attendance date cannot be null.");
        }
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("status", "Attendance status cannot be empty.");
        }
        String upper = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(upper)) {
            throw new ValidationException("status", "Invalid attendance status: '" + status + "'. Must be Present, Absent, Late, or Excused.");
        }
        // Capitalize nicely: "Present", "Absent", "Late", "Excused"
        this.status = upper.charAt(0) + upper.substring(1).toLowerCase();
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks != null ? remarks.trim() : "";
    }

    @JsonIgnore
    public boolean isPresent() {
        return "Present".equalsIgnoreCase(status);
    }

    @JsonIgnore
    public boolean isAbsent() {
        return "Absent".equalsIgnoreCase(status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Attendance that = (Attendance) o;
        return Objects.equals(studentId, that.studentId) && Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, date);
    }

    @Override
    public String toString() {
        return studentId + " on " + date + ": " + status + (remarks.isEmpty() ? "" : " (" + remarks + ")");
    }
}
