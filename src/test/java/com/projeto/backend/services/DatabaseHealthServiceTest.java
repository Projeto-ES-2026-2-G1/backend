package com.projeto.backend.services;

import com.projeto.backend.common.logging.service.LoggingService;
import com.projeto.backend.dto.DatabaseHealthResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatabaseHealthServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private LoggingService loggingService;

    @InjectMocks
    private DatabaseHealthServiceImpl service;

    @Test
    void shouldReturnUpWhenQuerySucceeds() {
        when(jdbcTemplate.queryForObject("SELECT 1", Integer.class)).thenReturn(1);

        DatabaseHealthResponse response = service.checkHealth();

        assertEquals("UP", response.status());
        assertEquals("postgresql", response.database());
    }

    @Test
    void shouldReturnDownAndLogWhenQueryFails() {
        when(jdbcTemplate.queryForObject(anyString(), eq(Integer.class)))
                .thenThrow(new DataAccessResourceFailureException("connection refused"));

        DatabaseHealthResponse response = service.checkHealth();

        assertEquals("DOWN", response.status());
        verify(loggingService).warn(anyString(), any());
    }
}
