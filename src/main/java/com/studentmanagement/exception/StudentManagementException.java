package com.studentmanagement.exception;

/**
 * Base unchecked exception for all domain and business logic errors
 * in the Student Management System.
 */
public class StudentManagementException extends RuntimeException {

    public StudentManagementException(String message) {
        super(message);
    }

    public StudentManagementException(String message, Throwable cause) {
        super(message, cause);
    }
}
