package org.example.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents an immutable employee record.
 */
public final class Employee {

    private final int employeeId;
    private final String name;
    private final String department;
    private final BigDecimal salary;

    public Employee(int employeeId, String name,
                    String department, BigDecimal salary) {

        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof Employee employee)) {
            return false;
        }

        return employeeId == employee.employeeId
                && Objects.equals(name, employee.name)
                && Objects.equals(department, employee.department)
                && Objects.equals(salary, employee.salary);
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId, name, department, salary);
    }

    @Override
    public String toString() {

        return String.format(
                "Employee{id=%d, name='%s', department='%s', salary=%s}",
                employeeId, name, department, salary
        );
    }
}