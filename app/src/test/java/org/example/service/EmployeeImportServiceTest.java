package org.example.service;

import org.example.config.DatabaseConfig;
import org.example.exceptions.EmployeeFileException;
import org.example.exceptions.InvalidEmployeeException;
import org.example.model.Employee;
import org.example.repository.EmployeeRepository;
import org.example.repository.JdbcEmployeeRepository;
import org.example.util.EmployeeCsvReader;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests employee imports and transaction rollback.
 */
@SpringJUnitConfig({
        DatabaseConfig.class,
        JdbcEmployeeRepository.class,
        EmployeeCsvReader.class,
        EmployeeImportService.class
})
class EmployeeImportServiceTest {

    private static final String HEADER =
            "EmployeeID,Name,Department,Salary\n";

    @TempDir
    Path tempDirectory;

    @Autowired
    private EmployeeImportService importService;

    @Autowired
    private EmployeeRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM employees");
    }

    @Test
    void shouldImportEmployeesSuccessfully() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT,82000\n"
                        + "102,Meena Raj,Finance,90000\n"
                        + "103,Ravi Shankar,HR,60000\n"
        );

        int importedCount = importService.importEmployees(file);

        assertEquals(3, importedCount);
        assertEquals(3, repository.findAll().size());
    }

    @Test
    void shouldRejectMissingEmployeeFile() {

        Path file = tempDirectory.resolve("missing.csv");

        assertThrows(
                EmployeeFileException.class,
                () -> importService.importEmployees(file)
        );

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldRejectInvalidEmployeeRecords() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT,82000\n"
                        + "102,,Finance,90000\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> importService.importEmployees(file)
        );

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldHandleEmptyEmployeeFile() throws IOException {

        Path file = createCsvFile("");

        assertEquals(0, importService.importEmployees(file));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldRollbackImportWhenDuplicateIdExists()
            throws IOException {

        saveExistingEmployee();

        Path file = createCsvFile(
                "102,Meena Raj,Finance,90000\n"
                        + "101,Duplicate Employee,HR,60000\n"
        );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> importService.importEmployees(file)
        );

        assertEquals(1, repository.findAll().size());
        assertTrue(repository.findById(102).isEmpty());
    }

    @Test
    void shouldPreserveExistingEmployeesAfterRollback()
            throws IOException {

        saveExistingEmployee();

        Path file = createCsvFile(
                "103,Ravi Shankar,HR,60000\n"
                        + "101,Duplicate Employee,IT,95000\n"
        );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> importService.importEmployees(file)
        );

        Employee employee =
                repository.findById(101).orElseThrow();

        assertEquals("Arun Kumar", employee.getName());
        assertEquals(1, repository.findAll().size());
    }

    private void saveExistingEmployee() {

        repository.save(new Employee(
                101,
                "Arun Kumar",
                "IT",
                new BigDecimal("82000.00")
        ));
    }

    private Path createCsvFile(String records) throws IOException {

        Path file = tempDirectory.resolve("employees.csv");

        return Files.writeString(file, HEADER + records);
    }
}