package com.fooddelivery.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseStartupHealthIndicator {

    private static final Logger log = LoggerFactory.getLogger(DatabaseStartupHealthIndicator.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseStartupHealthIndicator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void checkDatabaseConnection() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            log.info("Database connection check succeeded.");
        } catch (DataAccessException ex) {
            log.error("Database connection check failed. Please verify MySQL is running and credentials are correct. {}", ex.getMessage());
        }
    }
}
