package org.example.exceptions;

/**
 * Indicates a failure while accessing an employee file.
 */
public class EmployeeFileException extends RuntimeException {

    public EmployeeFileException(String message, Throwable cause) {
        super(message, cause);
    }
}