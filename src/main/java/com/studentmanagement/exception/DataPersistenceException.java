package com.studentmanagement.exception;

/**
 * Thrown when file-based storage or serialization/deserialization encounters an error.
 */
public class DataPersistenceException extends StudentManagementException {

    public DataPersistenceException(String message) {
        super(message);
    }

    public DataPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
