package org.example.functional;

import org.example.model.Employee;

/**
 * Defines an operation that transforms an employee record.
 */
@FunctionalInterface
public interface EmployeeProcessor<T> {

    T process(Employee employee);
}