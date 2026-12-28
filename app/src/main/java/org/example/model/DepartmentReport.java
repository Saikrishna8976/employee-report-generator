package org.example.model;

import java.math.BigDecimal;

/**
 * Represents a department salary report.
 */
public final class DepartmentReport {

    private final String department;
    private final int employeeCount;
    private final BigDecimal totalSalary;
    private final BigDecimal averageSalary;

    public DepartmentReport(
            String department,
            int employeeCount,
            BigDecimal totalSalary,
            BigDecimal averageSalary) {

        this.department = department;
        this.employeeCount = employeeCount;
        this.totalSalary = totalSalary;
        this.averageSalary = averageSalary;
    }

    public String getDepartment() {
        return department;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public BigDecimal getTotalSalary() {
        return totalSalary;
    }

    public BigDecimal getAverageSalary() {
        return averageSalary;
    }

    @Override
    public String toString() {

        return """
                Department: %s
                Employee Count: %d
                Total Salary: %s
                Average Salary: %s
                """.formatted(
                department,
                employeeCount,
                totalSalary,
                averageSalary
        );
    }
}