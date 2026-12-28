package org.example.service;

import org.example.functional.EmployeeProcessor;
import org.example.model.Employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests Lambda-based employee processing and transformations.
 */
class EmployeeProcessorTest {

    private EmployeeProcessingService processingService;
    private List<Employee> employees;

    @BeforeEach
    void setUp() {

        processingService = new EmployeeProcessingService();

        employees = List.of(
                new Employee(
                        101, "Arun Kumar", "IT",
                        new BigDecimal("82000")
                ),
                new Employee(
                        102, "Meena Raj", "Finance",
                        new BigDecimal("90000")
                ),
                new Employee(
                        103, "Ravi Shankar", "HR",
                        new BigDecimal("60000")
                )
        );
    }

    @Test
    void shouldExtractEmployeeNamesUsingLambda() {

        EmployeeProcessor<String> processor =
                employee -> employee.getName();

        List<String> names =
                processingService.transformEmployees(
                        employees, processor
                );

        assertEquals(
                List.of("Arun Kumar", "Meena Raj", "Ravi Shankar"),
                names
        );
    }

    @Test
    void shouldTransformEmployeeNamesToUppercase() {

        List<String> names =
                processingService.transformEmployees(
                        employees,
                        employee -> employee.getName()
                                .toUpperCase(Locale.ROOT)
                );

        assertEquals(
                List.of("ARUN KUMAR", "MEENA RAJ", "RAVI SHANKAR"),
                names
        );
    }

    @Test
    void shouldCalculateIncreasedSalariesUsingLambda() {

        List<BigDecimal> salaries =
                processingService.transformEmployees(
                        employees,
                        employee -> employee.getSalary()
                                .multiply(new BigDecimal("1.10"))
                );

        assertEquals(
                List.of(
                        new BigDecimal("90200.00"),
                        new BigDecimal("99000.00"),
                        new BigDecimal("66000.00")
                ),
                salaries
        );
    }

    @Test
    void shouldFilterEmployeesUsingPredicate() {

        List<Employee> result =
                processingService.filterEmployees(
                        employees,
                        employee -> employee.getSalary()
                                .compareTo(new BigDecimal("70000")) > 0
                );

        assertEquals(2, result.size());
        assertEquals(101, result.get(0).getEmployeeId());
        assertEquals(102, result.get(1).getEmployeeId());
    }

    @Test
    void shouldFilterEmployeesByDepartmentUsingLambda() {

        List<Employee> result =
                processingService.filterEmployees(
                        employees,
                        employee -> employee.getDepartment().equals("IT")
                );

        assertEquals(1, result.size());
        assertEquals("Arun Kumar", result.get(0).getName());
    }

    @Test
    void shouldProcessEmployeeRecordsUsingConsumer() {

        List<Integer> processedIds = new ArrayList<>();

        processingService.processEmployees(
                employees,
                employee -> processedIds.add(employee.getEmployeeId())
        );

        assertEquals(
                List.of(101, 102, 103),
                processedIds
        );
    }

    @Test
    void shouldNotModifyOriginalEmployeeSalary() {

        processingService.transformEmployees(
                employees,
                employee -> employee.getSalary()
                        .multiply(new BigDecimal("1.10"))
        );

        assertEquals(
                new BigDecimal("82000"),
                employees.get(0).getSalary()
        );
    }

    @Test
    void shouldHandleEmptyEmployeeList() {

        List<Employee> emptyEmployees = List.of();

        assertTrue(processingService.transformEmployees(
                emptyEmployees, Employee::getName
        ).isEmpty());

        assertTrue(processingService.filterEmployees(
                emptyEmployees, employee -> true
        ).isEmpty());

        processingService.processEmployees(
                emptyEmployees,
                employee -> fail("No employee should be processed")
        );
    }
}