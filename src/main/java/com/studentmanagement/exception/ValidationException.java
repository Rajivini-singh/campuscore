package com.studentmanagement.exception;

/**
 * Thrown when domain entities or input parameters fail validation constraints
 * (e.g., empty fields, malformed email addresses, out-of-range marks).
 */
public class ValidationException extends StudentManagementException {

    private final String fieldName;

    public ValidationException(String message) {
        super(message);
        this.fieldName = null;
    }

    public ValidationException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
