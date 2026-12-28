package org.example.util;

import org.example.exceptions.InvalidEmployeeException;
import org.example.model.Employee;

import java.math.BigDecimal;

/**
 * Validates employee records.
 */
public final class EmployeeValidator {

    private static final int MAX_NAME_LENGTH = 255;
    private static final int MAX_DEPARTMENT_LENGTH = 100;

    private static final BigDecimal MAX_SALARY =
            new BigDecimal("9999999999.99");

    private EmployeeValidator() {
    }

    public static void validate(Employee employee) {

        validateEmployeeId(employee.getEmployeeId());

        validateText(
                employee.getName(), "Employee name", MAX_NAME_LENGTH
        );

        validateText(
                employee.getDepartment(),
                "Department", MAX_DEPARTMENT_LENGTH
        );

        validateSalary(employee.getSalary());
    }

    private static void validateEmployeeId(int employeeId) {

        if (employeeId <= 0) {
            throw new InvalidEmployeeException(
                    "Employee ID must be positive"
            );
        }
    }

    private static void validateText(
            String value, String fieldName, int maxLength) {

        if (value == null || value.isBlank()) {
            throw new InvalidEmployeeException(
                    fieldName + " cannot be empty"
            );
        }

        if (value.length() > maxLength) {
            throw new InvalidEmployeeException(
                    fieldName + " exceeds maximum length"
            );
        }
    }

    private static void validateSalary(BigDecimal salary) {

        if (salary == null || salary.signum() < 0) {
            throw new InvalidEmployeeException(
                    "Salary cannot be null or negative"
            );
        }

        if (salary.compareTo(MAX_SALARY) > 0) {
            throw new InvalidEmployeeException(
                    "Salary exceeds maximum allowed value"
            );
        }

        if (salary.stripTrailingZeros().scale() > 2) {
            throw new InvalidEmployeeException(
                    "Salary cannot exceed two decimal places"
            );
        }
    }
}