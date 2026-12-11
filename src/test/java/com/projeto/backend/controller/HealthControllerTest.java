package com.projeto.backend.controller;

import com.projeto.backend.dto.DatabaseHealthResponse;
import com.projeto.backend.exception.ApiExceptionHandler;
import com.projeto.backend.services.DatabaseHealthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HealthController.class)
@Import(ApiExceptionHandler.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DatabaseHealthService databaseHealthService;

    @Test
    void shouldCheckHealth() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void shouldCheckDatabaseHealthUp() throws Exception {
        DatabaseHealthResponse dbResponse = new DatabaseHealthResponse("UP", "postgresql", 15L);
        when(databaseHealthService.checkHealth()).thenReturn(dbResponse);

        mockMvc.perform(get("/api/health/db"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("postgresql"))
                .andExpect(jsonPath("$.latencyMs").value(15));
    }

    @Test
    void shouldCheckDatabaseHealthDown() throws Exception {
        DatabaseHealthResponse dbResponse = new DatabaseHealthResponse("DOWN", "postgresql", 250L);
        when(databaseHealthService.checkHealth()).thenReturn(dbResponse);

        mockMvc.perform(get("/api/health/db"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("DOWN"))
                .andExpect(jsonPath("$.database").value("postgresql"))
                .andExpect(jsonPath("$.latencyMs").value(250));
    }
}
