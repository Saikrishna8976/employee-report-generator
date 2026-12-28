package org.example.repository;

import org.example.config.DatabaseConfig;
import org.example.model.Employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests employee database operations using H2.
 */
@SpringJUnitConfig({
        DatabaseConfig.class,
        JdbcEmployeeRepository.class
})
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM employees");
    }

    @Test
    void shouldSaveEmployeeSuccessfully() {

        Employee employee = createEmployee(
                101, "Arun Kumar", "IT", "82000.00"
        );

        repository.save(employee);

        assertEquals(1, repository.findAll().size());
        assertEquals(
                employee,
                repository.findById(101).orElseThrow()
        );
    }

    @Test
    void shouldRetrieveAllEmployees() {

        saveSampleEmployees();

        List<Employee> employees = repository.findAll();

        assertEquals(3, employees.size());
        assertEquals(101, employees.get(0).getEmployeeId());
        assertEquals(102, employees.get(1).getEmployeeId());
        assertEquals(103, employees.get(2).getEmployeeId());
    }

    @Test
    void shouldReturnEmptyListWhenNoEmployeesExist() {

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldFindEmployeesByDepartment() {

        saveSampleEmployees();

        repository.save(
                createEmployee(104, "Priya Sharma", "IT", "95000")
        );

        List<Employee> employees =
                repository.findByDepartment("IT");

        assertEquals(2, employees.size());

        assertTrue(
                employees.stream()
                        .allMatch(e -> e.getDepartment().equals("IT"))
        );
    }

    @Test
    void shouldReturnEmptyListForUnknownDepartment() {

        saveSampleEmployees();

        assertTrue(
                repository.findByDepartment("Marketing").isEmpty()
        );
    }

    @Test
    void shouldFindEmployeeById() {

        saveSampleEmployees();

        Optional<Employee> result = repository.findById(102);

        assertTrue(result.isPresent());
        assertEquals("Meena Raj", result.orElseThrow().getName());
        assertEquals("Finance", result.orElseThrow().getDepartment());
    }

    @Test
    void shouldReturnEmptyForUnknownEmployeeId() {

        assertTrue(repository.findById(999).isEmpty());
    }

    @Test
    void shouldRejectDuplicateEmployeeId() {

        Employee employee = createEmployee(
                101, "Arun Kumar", "IT", "82000"
        );

        repository.save(employee);

        assertThrows(
                DuplicateKeyException.class,
                () -> repository.save(employee)
        );

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldRejectNegativeSalary() {

        Employee employee = createEmployee(
                101, "Arun Kumar", "IT", "-1000"
        );

        assertThrows(
                DataIntegrityViolationException.class,
                () -> repository.save(employee)
        );

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldRetrieveDistinctDepartments() {

        saveSampleEmployees();

        repository.save(
                createEmployee(104, "Priya Sharma", "IT", "95000")
        );

        List<String> departments =
                repository.findAllDepartments();

        assertEquals(
                List.of("Finance", "HR", "IT"),
                departments
        );
    }

    @Test
    void shouldSaveEmployeesUsingBatchInsert() {

        List<Employee> employees = List.of(
                createEmployee(101, "Arun Kumar", "IT", "82000"),
                createEmployee(102, "Meena Raj", "Finance", "90000"),
                createEmployee(103, "Ravi Shankar", "HR", "60000")
        );

        repository.saveAll(employees);

        assertEquals(3, repository.findAll().size());
        assertTrue(repository.findById(101).isPresent());
        assertTrue(repository.findById(102).isPresent());
        assertTrue(repository.findById(103).isPresent());
    }

    @Test
    void shouldHandleEmptyEmployeeBatch() {

        repository.saveAll(List.of());

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldPreserveEmployeeDetailsDuringBatchInsert() {

        Employee employee = createEmployee(
                101, "Arun Kumar", "IT", "82000.75"
        );

        repository.saveAll(List.of(employee));

        Employee savedEmployee =
                repository.findById(101).orElseThrow();

        assertEquals(employee, savedEmployee);
    }

    private void saveSampleEmployees() {

        repository.save(
                createEmployee(101, "Arun Kumar", "IT", "82000")
        );

        repository.save(
                createEmployee(102, "Meena Raj", "Finance", "90000")
        );

        repository.save(
                createEmployee(103, "Ravi Shankar", "HR", "60000")
        );
    }

    private Employee createEmployee(
            int id, String name, String department, String salary) {

        return new Employee(
                id, name, department, new BigDecimal(salary)
        );
    }
}