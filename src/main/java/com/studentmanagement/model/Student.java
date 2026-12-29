package com.studentmanagement.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.studentmanagement.exception.ValidationException;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Concrete entity representing a student in the institution.
 * Demonstrates Inheritance (extends Person), Encapsulation (validated fields),
 * and Polymorphism (implements abstract Person methods).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Student extends Person {

    private static final Pattern SEMESTER_PATTERN = Pattern.compile("^(Semester [1-8]|[1-8])$", Pattern.CASE_INSENSITIVE);

    private String department;
    private String semester;
    private LocalDate enrollmentDate;
    private String status;

    /**
     * Default constructor for JSON deserialization frameworks.
     */
    public Student() {
        super();
        this.status = "Active";
    }

    public Student(String studentId, String firstName, String lastName, String email,
                   String department, String semester, LocalDate enrollmentDate, String status) {
        super(studentId, firstName, lastName, email);
        setDepartment(department);
        setSemester(semester);
        this.enrollmentDate = enrollmentDate != null ? enrollmentDate : LocalDate.now();
        setStatus(status);
    }

    public Student(String studentId, String firstName, String lastName, String email,
                   String department, String semester) {
        this(studentId, firstName, lastName, email, department, semester, LocalDate.now(), "Active");
    }

    // ==========================================
    // Polymorphic Method Implementations
    // ==========================================

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public String getDetails() {
        return String.format("Student [ID: %s, Name: %s, Dept: %s, Semester: %s, Status: %s]",
                getStudentId(), getFullName(), department, semester, status);
    }

    // ==========================================
    // Student-specific Getters & Validated Setters
    // ==========================================

    /**
     * Alias for getId() for consistent student domain nomenclature.
     */
    public String getStudentId() {
        return getId();
    }

    public void setStudentId(String studentId) {
        setId(studentId);
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new ValidationException("department", "Department cannot be empty.");
        }
        this.department = department.trim();
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        if (semester == null || semester.trim().isEmpty()) {
            throw new ValidationException("semester", "Semester cannot be empty.");
        }
        String trimmed = semester.trim();
        if (!SEMESTER_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("semester", "Invalid semester value: '" + trimmed + "'. Must be Semester 1 through 8.");
        }
        // Normalize "1" to "Semester 1" if needed
        if (trimmed.length() == 1) {
            this.semester = "Semester " + trimmed;
        } else {
            this.semester = trimmed;
        }
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate != null ? enrollmentDate : LocalDate.now();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = (status != null && !status.trim().isEmpty()) ? status.trim() : "Active";
    }

    @Override
    public String toString() {
        return getFullName() + " (" + getStudentId() + ")";
    }
}

class abstract{
}

}