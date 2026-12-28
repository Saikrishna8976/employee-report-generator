package org.example.exceptions;

/**
 * Indicates a failure during report generation.
 */
public class ReportGenerationException extends RuntimeException {

    public ReportGenerationException(
            String message, Throwable cause) {

        super(message, cause);
    }
}