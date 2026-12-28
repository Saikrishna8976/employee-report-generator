package org.example.service;

import org.example.functional.EmployeeProcessor;
import org.example.model.Employee;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Processes employee records using functional interfaces.
 */
@Service
public class EmployeeProcessingService {

    /**
     * Transforms employees using a custom processor.
     */
    public <T> List<T> transformEmployees(
            List<Employee> employees,
            EmployeeProcessor<T> processor) {

        return employees.stream()
                .map(processor::process)
                .toList();
    }

    /**
     * Filters employees using the supplied condition.
     */
    public List<Employee> filterEmployees(
            List<Employee> employees,
            Predicate<Employee> predicate) {

        return employees.stream()
                .filter(predicate)
                .toList();
    }

    /**
     * Performs an action on each employee.
     */
    public void processEmployees(
            List<Employee> employees,
            Consumer<Employee> consumer) {

        employees.forEach(consumer);
    }
}