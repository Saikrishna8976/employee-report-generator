package org.example.repository;

import org.example.model.Employee;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Implements employee database operations using Spring JDBC.
 */
@Repository
public class JdbcEmployeeRepository implements EmployeeRepository {

    private static final int BATCH_SIZE = 100;

    private static final String INSERT_EMPLOYEE = """
            INSERT INTO employees
                (employee_id, name, department, salary)
            VALUES (?, ?, ?, ?)
            """;

    private static final String SELECT_ALL_EMPLOYEES = """
            SELECT employee_id, name, department, salary
            FROM employees
            ORDER BY employee_id
            """;

    private static final String SELECT_BY_DEPARTMENT = """
            SELECT employee_id, name, department, salary
            FROM employees
            WHERE department = ?
            ORDER BY employee_id
            """;

    private static final String SELECT_BY_ID = """
            SELECT employee_id, name, department, salary
            FROM employees
            WHERE employee_id = ?
            """;

    private static final String SELECT_DEPARTMENTS = """
            SELECT DISTINCT department
            FROM employees
            ORDER BY department
            """;

    private static final RowMapper<Employee> EMPLOYEE_ROW_MAPPER =
            (resultSet, rowNumber) -> new Employee(
                    resultSet.getInt("employee_id"),
                    resultSet.getString("name"),
                    resultSet.getString("department"),
                    resultSet.getBigDecimal("salary")
            );

    private final JdbcTemplate jdbcTemplate;

    public JdbcEmployeeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(Employee employee) {

        jdbcTemplate.update(
                INSERT_EMPLOYEE,
                statement -> setEmployeeParameters(statement, employee)
        );
    }

    @Override
    public void saveAll(List<Employee> employees) {

        if (employees.isEmpty()) {
            return;
        }

        jdbcTemplate.batchUpdate(
                INSERT_EMPLOYEE,
                employees,
                BATCH_SIZE,
                this::setEmployeeParameters
        );
    }

    private void setEmployeeParameters(
            PreparedStatement statement, Employee employee)
            throws SQLException {

        statement.setInt(1, employee.getEmployeeId());
        statement.setString(2, employee.getName());
        statement.setString(3, employee.getDepartment());
        statement.setBigDecimal(4, employee.getSalary());
    }

    @Override
    public List<Employee> findAll() {

        return jdbcTemplate.query(
                SELECT_ALL_EMPLOYEES,
                EMPLOYEE_ROW_MAPPER
        );
    }

    @Override
    public List<Employee> findByDepartment(String department) {

        return jdbcTemplate.query(
                SELECT_BY_DEPARTMENT,
                EMPLOYEE_ROW_MAPPER,
                department
        );
    }

    @Override
    public Optional<Employee> findById(int employeeId) {

        return jdbcTemplate.query(
                SELECT_BY_ID,
                EMPLOYEE_ROW_MAPPER,
                employeeId
        ).stream().findFirst();
    }

    @Override
    public List<String> findAllDepartments() {

        return jdbcTemplate.queryForList(
                SELECT_DEPARTMENTS,
                String.class
        );
    }
}