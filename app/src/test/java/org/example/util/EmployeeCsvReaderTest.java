package org.example.util;

import org.example.exceptions.EmployeeFileException;
import org.example.exceptions.InvalidEmployeeException;
import org.example.model.Employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests CSV parsing and employee data validation.
 */
class EmployeeCsvReaderTest {

    private static final String HEADER =
            "EmployeeID,Name,Department,Salary\n";

    @TempDir
    Path tempDirectory;

    private EmployeeCsvReader csvReader;

    @BeforeEach
    void setUp() {
        csvReader = new EmployeeCsvReader();
    }

    @Test
    void shouldParseValidEmployeeRecords() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT,82000\n"
                        + "102,Meena Raj,Finance,90000\n"
                        + "103,Ravi Shankar,HR,60000\n"
        );

        List<Employee> employees = csvReader.readEmployees(file);

        assertEquals(3, employees.size());

        Employee employee = employees.get(0);

        assertEquals(101, employee.getEmployeeId());
        assertEquals("Arun Kumar", employee.getName());
        assertEquals("IT", employee.getDepartment());
        assertEquals(
                0,
                new BigDecimal("82000").compareTo(employee.getSalary())
        );
    }

    @Test
    void shouldThrowExceptionWhenFileDoesNotExist() {

        Path missingFile = tempDirectory.resolve("missing.csv");

        assertThrows(
                EmployeeFileException.class,
                () -> csvReader.readEmployees(missingFile)
        );
    }

    @Test
    void shouldRejectRowWithMissingColumn() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectRowWithExtraColumn() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT,82000,Extra\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectEmptyEmployeeName() throws IOException {

        Path file = createCsvFile(
                "101,,IT,82000\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectEmptyDepartment() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,,82000\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectInvalidEmployeeId() throws IOException {

        Path file = createCsvFile(
                "ABC,Arun Kumar,IT,82000\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectNegativeEmployeeId() throws IOException {

        Path file = createCsvFile(
                "-101,Arun Kumar,IT,82000\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectNonNumericSalary() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT,INVALID\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectNegativeSalary() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT,-82000\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectDuplicateEmployeeIds() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT,82000\n"
                        + "101,Meena Raj,Finance,90000\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldParseQuotedNameContainingComma() throws IOException {

        Path file = createCsvFile(
                "101,\"Kumar, Arun\",IT,82000\n"
        );

        List<Employee> employees = csvReader.readEmployees(file);

        assertEquals(1, employees.size());
        assertEquals("Kumar, Arun", employees.get(0).getName());
    }

    @Test
    void shouldRejectInvalidHeaders() throws IOException {

        Path file = tempDirectory.resolve("invalid.csv");

        Files.writeString(
                file,
                "ID,Name,Department,Salary\n101,Arun,IT,82000\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectMalformedQuotedField() throws IOException {

        Path file = createCsvFile(
                "101,\"Arun Kumar,IT,82000\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldRejectSalaryWithExcessDecimalPlaces()
            throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT,82000.123\n"
        );

        assertThrows(
                InvalidEmployeeException.class,
                () -> csvReader.readEmployees(file)
        );
    }

    @Test
    void shouldParseDecimalSalary() throws IOException {

        Path file = createCsvFile(
                "101,Arun Kumar,IT,82000.75\n"
        );

        Employee employee = csvReader.readEmployees(file).get(0);

        assertEquals(
                new BigDecimal("82000.75"),
                employee.getSalary()
        );
    }

    @Test
    void shouldReturnEmptyListForHeaderOnlyFile()
            throws IOException {

        Path file = createCsvFile("");

        assertTrue(csvReader.readEmployees(file).isEmpty());
    }

    private Path createCsvFile(String records) throws IOException {

        Path file = tempDirectory.resolve("employees.csv");

        return Files.writeString(file, HEADER + records);
    }
}