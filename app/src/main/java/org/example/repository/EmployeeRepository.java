package org.example.repository;

import org.example.model.Employee;

import java.util.List;
import java.util.Optional;

/**
 * Defines employee database operations.
 */
public interface EmployeeRepository {

    void save(Employee employee);

    /**
     * Inserts multiple employee records using batch processing.
     *
     * @param employees the employees to save
     */
    void saveAll(List<Employee> employees);

    List<Employee> findAll();

    List<Employee> findByDepartment(String department);

    Optional<Employee> findById(int employeeId);

    List<String> findAllDepartments();
}