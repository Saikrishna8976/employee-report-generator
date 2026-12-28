package org.example.service;

import org.example.model.Employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests employee analytics using Streams.
 */
class EmployeeAnalyticsServiceTest {

    private EmployeeAnalyticsService analyticsService;
    private List<Employee> employees;

    @BeforeEach
    void setUp() {

        analyticsService = new EmployeeAnalyticsService();

        employees = List.of(
                createEmployee(101, "Arun Kumar", "IT", "82000"),
                createEmployee(102, "Meena Raj", "Finance", "90000"),
                createEmployee(103, "Ravi Shankar", "HR", "60000"),
                createEmployee(104, "Priya Sharma", "IT", "95000"),
                createEmployee(105, "Karthik Raj", "Finance", "75000"),
                createEmployee(106, "Divya Kumar", "HR", "65000")
        );
    }

    @Test
    void shouldFilterEmployeesAboveSalaryThreshold() {

        List<Employee> result =
                analyticsService.filterBySalary(
                        employees, new BigDecimal("70000")
                );

        assertEquals(4, result.size());

        assertTrue(result.stream().allMatch(
                employee -> employee.getSalary()
                        .compareTo(new BigDecimal("70000")) > 0
        ));
    }

    @Test
    void shouldExcludeEmployeesWithSalaryEqualToThreshold() {

        List<Employee> records = List.of(
                createEmployee(107, "Employee One", "IT", "70000"),
                createEmployee(108, "Employee Two", "IT", "70001")
        );

        List<Employee> result =
                analyticsService.filterBySalary(
                        records, new BigDecimal("70000")
                );

        assertEquals(1, result.size());
        assertEquals(108, result.get(0).getEmployeeId());
    }

    @Test
    void shouldReturnEmptyListWhenNoSalaryMatches() {

        List<Employee> result =
                analyticsService.filterBySalary(
                        employees, new BigDecimal("100000")
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldGroupEmployeesByDepartment() {

        Map<String, List<Employee>> result =
                analyticsService.groupByDepartment(employees);

        assertEquals(3, result.size());
        assertEquals(2, result.get("IT").size());
        assertEquals(2, result.get("Finance").size());
        assertEquals(2, result.get("HR").size());

        assertTrue(result.get("IT").stream().allMatch(
                employee -> employee.getDepartment().equals("IT")
        ));
    }

    @Test
    void shouldCalculateAverageSalaryByDepartment() {

        Map<String, BigDecimal> result =
                analyticsService.averageSalaryByDepartment(employees);

        assertEquals(3, result.size());

        assertEquals(new BigDecimal("88500.00"), result.get("IT"));
        assertEquals(new BigDecimal("82500.00"), result.get("Finance"));
        assertEquals(new BigDecimal("62500.00"), result.get("HR"));
    }

    @Test
    void shouldRoundAverageSalaryToTwoDecimalPlaces() {

        List<Employee> records = List.of(
                createEmployee(101, "Employee One", "IT", "100"),
                createEmployee(102, "Employee Two", "IT", "100"),
                createEmployee(103, "Employee Three", "IT", "101")
        );

        Map<String, BigDecimal> result =
                analyticsService.averageSalaryByDepartment(records);

        assertEquals(new BigDecimal("100.33"), result.get("IT"));
    }

    @Test
    void shouldFindHighestPaidEmployee() {

        Optional<Employee> result =
                analyticsService.findHighestPaidEmployee(employees);

        assertTrue(result.isPresent());

        Employee employee = result.orElseThrow();

        assertEquals(104, employee.getEmployeeId());
        assertEquals("Priya Sharma", employee.getName());
        assertEquals(new BigDecimal("95000"), employee.getSalary());
    }

    @Test
    void shouldSortEmployeesBySalaryDescending() {

        List<Employee> result =
                analyticsService.sortBySalaryDescending(employees);

        List<Integer> employeeIds = result.stream()
                .map(Employee::getEmployeeId)
                .toList();

        assertEquals(
                List.of(104, 102, 101, 105, 106, 103),
                employeeIds
        );
    }

    @Test
    void shouldCalculateTotalSalary() {

        BigDecimal total =
                analyticsService.calculateTotalSalary(employees);

        assertEquals(new BigDecimal("467000.00"), total);
    }

    @Test
    void shouldCalculateAverageSalary() {

        BigDecimal average =
                analyticsService.calculateAverageSalary(employees);

        assertEquals(new BigDecimal("77833.33"), average);
    }

    @Test
    void shouldHandleEmptyEmployeeList() {

        List<Employee> emptyEmployees = List.of();

        assertTrue(analyticsService.filterBySalary(
                emptyEmployees, new BigDecimal("70000")
        ).isEmpty());

        assertTrue(analyticsService.groupByDepartment(emptyEmployees)
                .isEmpty());
        assertTrue(analyticsService.averageSalaryByDepartment(
                emptyEmployees).isEmpty());
        assertTrue(analyticsService.findHighestPaidEmployee(
                emptyEmployees).isEmpty());
        assertTrue(analyticsService.sortBySalaryDescending(
                emptyEmployees).isEmpty());

        assertEquals(new BigDecimal("0.00"),
                analyticsService.calculateTotalSalary(emptyEmployees));
        assertEquals(new BigDecimal("0.00"),
                analyticsService.calculateAverageSalary(emptyEmployees));
    }

    @Test
    void shouldNotModifyOriginalEmployeeList() {

        List<Integer> originalIds = employees.stream()
                .map(Employee::getEmployeeId)
                .toList();

        analyticsService.sortBySalaryDescending(employees);

        List<Integer> currentIds = employees.stream()
                .map(Employee::getEmployeeId)
                .toList();

        assertEquals(originalIds, currentIds);
    }

    private Employee createEmployee(
            int id, String name, String department, String salary) {

        return new Employee(
                id, name, department, new BigDecimal(salary)
        );
    }
}