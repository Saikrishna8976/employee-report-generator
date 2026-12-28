package org.example.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests Spring database configuration.
 */
@SpringJUnitConfig(DatabaseConfig.class)
class DatabaseConfigTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JdbcTransactionManager transactionManager;

    @Test
    void shouldCreateDataSource() {
        assertNotNull(dataSource);
    }

    @Test
    void shouldEstablishDatabaseConnection() throws SQLException {

        try (Connection connection = dataSource.getConnection()) {
            assertFalse(connection.isClosed());
            assertTrue(connection.isValid(2));
        }
    }

    @Test
    void shouldCreateJdbcTemplate() {
        assertNotNull(jdbcTemplate);
        assertSame(dataSource, jdbcTemplate.getDataSource());
    }

    @Test
    void shouldCreateTransactionManager() {
        assertNotNull(transactionManager);
        assertSame(dataSource, transactionManager.getDataSource());
    }

    @Test
    void shouldInitializeEmployeeTable() {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employees",
                Integer.class
        );

        assertNotNull(count);
        assertTrue(count >= 0);
    }

    @Test
    void shouldUseTestDatabase() throws SQLException {

        try (Connection connection = dataSource.getConnection()) {

            String url = connection.getMetaData().getURL();

            assertTrue(url.contains("employeetestdb"));
        }
    }
}