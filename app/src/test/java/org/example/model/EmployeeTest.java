package org.example.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests employee properties and value equality.
 */
class EmployeeTest {

    @Test
    void shouldCreateEmployeeSuccessfully() {

        Employee employee = new Employee(
                101, "Arun Kumar", "IT",
                new BigDecimal("82000.00")
        );

        assertEquals(101, employee.getEmployeeId());
        assertEquals("Arun Kumar", employee.getName());
        assertEquals("IT", employee.getDepartment());
        assertEquals(
                new BigDecimal("82000.00"),
                employee.getSalary()
        );
    }

    @Test
    void shouldPreserveSalaryPrecision() {

        Employee employee = new Employee(
                102, "Meena Raj", "Finance",
                new BigDecimal("90000.75")
        );

        assertEquals(
                new BigDecimal("90000.75"),
                employee.getSalary()
        );
    }

    @Test
    void shouldConsiderIdenticalEmployeesEqual() {

        Employee first = new Employee(
                101, "Arun Kumar", "IT",
                new BigDecimal("82000.00")
        );

        Employee second = new Employee(
                101, "Arun Kumar", "IT",
                new BigDecimal("82000.00")
        );

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldConsiderDifferentEmployeesUnequal() {

        Employee first = new Employee(
                101, "Arun Kumar", "IT",
                new BigDecimal("82000.00")
        );

        Employee second = new Employee(
                102, "Meena Raj", "Finance",
                new BigDecimal("90000.00")
        );

        assertNotEquals(first, second);
    }

    @Test
    void shouldProvideReadableEmployeeDetails() {

        Employee employee = new Employee(
                101, "Arun Kumar", "IT",
                new BigDecimal("82000.00")
        );

        String details = employee.toString();

        assertTrue(details.contains("101"));
        assertTrue(details.contains("Arun Kumar"));
        assertTrue(details.contains("IT"));
        assertTrue(details.contains("82000.00"));
    }
}