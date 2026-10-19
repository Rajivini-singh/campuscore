package com.studentmanagement.exception;

/**
 * Thrown when an operation targets a student ID that is not present in the system.
 */
public class StudentNotFoundException extends StudentManagementException {

    private final String studentId;

    public StudentNotFoundException(String studentId) {
        super("No student found with ID '" + studentId + "'.");
        this.studentId = studentId;
    }

    public String getStudentId() {
        return studentId;
    }
}
