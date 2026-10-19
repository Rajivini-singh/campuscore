package com.studentmanagement.exception;

/**
 * Thrown when attempting to register a student with an identifier that already exists.
 */
public class DuplicateStudentException extends StudentManagementException {

    private final String studentId;

    public DuplicateStudentException(String studentId) {
        super("A student with ID '" + studentId + "' already exists in the system.");
        this.studentId = studentId;
    }

    public String getStudentId() {
        return studentId;
    }
}
