package com.projeto.backend.common.logging;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.common.logging.service.LoggingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoggingIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoggingService loggingService;

    @Test
    void shouldGenerateCorrelationIdWhenMissing() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(header().exists("X-Correlation-ID"));
    }

    @Test
    void shouldGenerateCorrelationIdWhenBlank() throws Exception {
        mockMvc.perform(get("/api/health").header("X-Correlation-ID", "   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(result -> {
                    String header = result.getResponse().getHeader("X-Correlation-ID");
                    assertFalse(header == null || header.isBlank());
                });
    }

    @Test
    void shouldPropagateCorrelationIdWhenProvided() throws Exception {
        String testId = UUID.randomUUID().toString();

        mockMvc.perform(get("/api/health").header("X-Correlation-ID", testId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(header().string("X-Correlation-ID", testId));
    }

    @Test
    void shouldExecuteLoggingServiceMethods() {
        loggingService.info("Info message from test");
        loggingService.warn("Warning message from test");
        loggingService.error("Error message from test", new RuntimeException("Simulated exception"));
        loggingService.logEvent("TEST_EVENT", Map.of("key", "value"));
    }
}
