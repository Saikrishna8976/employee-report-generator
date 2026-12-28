package org.example.service;

import org.example.model.Employee;
import org.example.repository.EmployeeRepository;
import org.example.util.EmployeeCsvReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.util.List;

/**
 * Coordinates employee file imports and database transactions.
 */
@Service
public class EmployeeImportService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(EmployeeImportService.class);

    private final EmployeeCsvReader csvReader;
    private final EmployeeRepository repository;

    public EmployeeImportService(
            EmployeeCsvReader csvReader,
            EmployeeRepository repository) {

        this.csvReader = csvReader;
        this.repository = repository;
    }

    /**
     * Imports employee records within a single transaction.
     *
     * @param filePath the employee CSV file
     * @return the number of imported employees
     */
    @Transactional
    public int importEmployees(Path filePath) {

        LOGGER.info("Starting employee import");

        List<Employee> employees =
                csvReader.readEmployees(filePath);

        repository.saveAll(employees);

        LOGGER.info(
                "Processed {} employees for import",
                employees.size()
        );

        return employees.size();
    }
}