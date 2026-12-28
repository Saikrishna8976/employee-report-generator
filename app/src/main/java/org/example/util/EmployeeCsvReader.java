package org.example.util;

import org.apache.commons.csv.CSVException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import org.example.exceptions.EmployeeFileException;
import org.example.exceptions.InvalidEmployeeException;
import org.example.model.Employee;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

/**
 * Reads and validates employee records from CSV files.
 */
@Component
public class EmployeeCsvReader {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(EmployeeCsvReader.class);

    private static final String EMPLOYEE_ID = "EmployeeID";
    private static final String NAME = "Name";
    private static final String DEPARTMENT = "Department";
    private static final String SALARY = "Salary";

    private static final List<String> EXPECTED_HEADERS =
            List.of(EMPLOYEE_ID, NAME, DEPARTMENT, SALARY);

    private static final CSVFormat CSV_FORMAT =
            CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setTrim(true)
                    .get();

    /**
     * Reads employee records from the specified CSV file.
     *
     * @param filePath the CSV file path
     * @return the validated employee records
     */
    public List<Employee> readEmployees(Path filePath) {

        try (Reader reader = Files.newBufferedReader(filePath);
             CSVParser parser = CSV_FORMAT.parse(reader)) {

            validateHeaders(parser);

            List<Employee> employees = parseRecords(parser);

            LOGGER.info("Parsed {} employee records", employees.size());

            return employees;

        } catch (CSVException e) {
            throw new InvalidEmployeeException("Malformed CSV file", e);
        } catch (UncheckedIOException e) {
            throw handleReadFailure(filePath, e.getCause());
        } catch (IOException e) {
            throw handleReadFailure(filePath, e);
        } catch (IllegalArgumentException e) {
            throw new InvalidEmployeeException("Invalid CSV structure", e);
        }
    }

    private void validateHeaders(CSVParser parser) {

        if (!EXPECTED_HEADERS.equals(parser.getHeaderNames())) {
            throw new InvalidEmployeeException(
                    "Invalid CSV headers. Expected: " + EXPECTED_HEADERS
            );
        }
    }

    private List<Employee> parseRecords(CSVParser parser) {

        List<Employee> employees = new ArrayList<>();
        Set<Integer> employeeIds = new HashSet<>();

        for (CSVRecord record : parser) {

            Employee employee = parseEmployee(record);

            validateUniqueId(employee, employeeIds);

            employees.add(employee);
        }

        return employees;
    }

    private Employee parseEmployee(CSVRecord record) {

        validateColumnCount(record);

        try {
            Employee employee = new Employee(
                    Integer.parseInt(record.get(EMPLOYEE_ID)),
                    record.get(NAME),
                    record.get(DEPARTMENT),
                    new BigDecimal(record.get(SALARY))
            );

            EmployeeValidator.validate(employee);

            return employee;

        } catch (NumberFormatException e) {
            throw new InvalidEmployeeException(
                    "Invalid numeric value in record "
                            + record.getRecordNumber(), e
            );
        }
    }

    private void validateColumnCount(CSVRecord record) {

        if (record.size() != EXPECTED_HEADERS.size()) {
            throw new InvalidEmployeeException(
                    "Invalid column count in record "
                            + record.getRecordNumber()
            );
        }
    }

    private void validateUniqueId(
            Employee employee, Set<Integer> employeeIds) {

        if (!employeeIds.add(employee.getEmployeeId())) {
            throw new InvalidEmployeeException(
                    "Duplicate employee ID: "
                            + employee.getEmployeeId()
            );
        }
    }

    private RuntimeException handleReadFailure(
            Path filePath, IOException cause) {

        if (cause instanceof CSVException) {
            return new InvalidEmployeeException(
                    "Malformed CSV file", cause
            );
        }

        LOGGER.error("Failed to read employee file: {}", filePath, cause);

        return new EmployeeFileException(
                "Unable to read employee file: " + filePath, cause
        );
    }
}