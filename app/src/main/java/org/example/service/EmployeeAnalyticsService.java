package org.example.service;

import org.example.model.Employee;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Performs employee salary and department analysis using Streams.
 */
@Service
public class EmployeeAnalyticsService {

    private static final int SALARY_SCALE = 2;

    private static final RoundingMode ROUNDING_MODE =
            RoundingMode.HALF_UP;

    private static final BigDecimal ZERO_SALARY =
            BigDecimal.ZERO.setScale(SALARY_SCALE);

    /**
     * Filters employees earning above the specified salary.
     */
    public List<Employee> filterBySalary(
            List<Employee> employees, BigDecimal threshold) {

        return employees.stream()
                .filter(employee -> employee.getSalary()
                        .compareTo(threshold) > 0)
                .toList();
    }

    /**
     * Groups employees by department.
     */
    public Map<String, List<Employee>> groupByDepartment(
            List<Employee> employees) {

        return employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment
                ));
    }

    /**
     * Calculates the average salary of each department.
     */
    public Map<String, BigDecimal> averageSalaryByDepartment(
            List<Employee> employees) {

        return employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                this::calculateAverageSalary
                        )
                ));
    }

    /**
     * Finds the employee with the highest salary.
     */
    public Optional<Employee> findHighestPaidEmployee(
            List<Employee> employees) {

        return employees.stream()
                .max(Comparator.comparing(Employee::getSalary));
    }

    /**
     * Sorts employees by salary in descending order.
     */
    public List<Employee> sortBySalaryDescending(
            List<Employee> employees) {

        return employees.stream()
                .sorted(Comparator.comparing(Employee::getSalary)
                        .reversed())
                .toList();
    }

    /**
     * Calculates the total salary of all employees.
     */
    public BigDecimal calculateTotalSalary(
            List<Employee> employees) {

        return employees.stream()
                .map(Employee::getSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(SALARY_SCALE, ROUNDING_MODE);
    }

    /**
     * Calculates the average salary of employees.
     */
    public BigDecimal calculateAverageSalary(
            List<Employee> employees) {

        if (employees.isEmpty()) {
            return ZERO_SALARY;
        }

        return calculateTotalSalary(employees)
                .divide(
                        BigDecimal.valueOf(employees.size()),
                        SALARY_SCALE,
                        ROUNDING_MODE
                );
    }
}