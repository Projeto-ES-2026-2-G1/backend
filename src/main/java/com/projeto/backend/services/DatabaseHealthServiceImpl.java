package com.projeto.backend.services;

import com.projeto.backend.common.logging.service.LoggingService;
import com.projeto.backend.dto.DatabaseHealthResponse;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class DatabaseHealthServiceImpl implements DatabaseHealthService {

    private static final String HEALTH_CHECK_QUERY = "SELECT 1";
    private static final String STATUS_UP = "UP";
    private static final String STATUS_DOWN = "DOWN";
    private static final String DATABASE_POSTGRESQL = "postgresql";

    private final JdbcTemplate jdbcTemplate;
    private final LoggingService loggingService;

    public DatabaseHealthServiceImpl(JdbcTemplate jdbcTemplate, LoggingService loggingService) {
        this.jdbcTemplate = jdbcTemplate;
        this.loggingService = loggingService;
    }

    @Override
    public DatabaseHealthResponse checkHealth() {
        long start = System.nanoTime();
        try {
            jdbcTemplate.queryForObject(HEALTH_CHECK_QUERY, Integer.class);
            return new DatabaseHealthResponse(STATUS_UP, DATABASE_POSTGRESQL, elapsedMs(start));
        } catch (DataAccessException ex) {
            loggingService.warn("Database health check failed: {}", ex.getMessage());
            return new DatabaseHealthResponse(STATUS_DOWN, DATABASE_POSTGRESQL, elapsedMs(start));
        }
    }

    private long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
