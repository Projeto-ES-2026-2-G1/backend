package com.projeto.backend.common.logging.filter;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorrelationIdFilterTest {

    private CorrelationIdFilter filter;
    private Logger filterLogger;
    private ListAppender<ILoggingEvent> listAppender;

    @BeforeEach
    void setUp() {
        filter = new CorrelationIdFilter();
        org.slf4j.Logger slf4jLogger = LoggerFactory.getLogger(CorrelationIdFilter.class);
        if (!(slf4jLogger instanceof Logger logbackLogger)) {
            throw new IllegalStateException("Expected Logback logger");
        }
        filterLogger = logbackLogger;
        listAppender = new ListAppender<>();
        listAppender.start();
        filterLogger.addAppender(listAppender);
    }

    @AfterEach
    void tearDown() {
        filterLogger.detachAppender(listAppender);
        listAppender.stop();
        MDC.clear();
    }

    @Test
    void shouldGenerateCorrelationIdLogDurationAndClearMdcWhenHeaderMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/health");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(200);
        AtomicReference<String> mdcTraceId = new AtomicReference<>();

        FilterChain chain = (req, res) -> mdcTraceId.set(MDC.get("traceId"));

        filter.doFilter(request, response, chain);

        String responseCorrelationId = response.getHeader("X-Correlation-ID");
        assertNotNull(responseCorrelationId);
        assertDoesNotThrow(() -> UUID.fromString(responseCorrelationId));
        assertEquals(responseCorrelationId, mdcTraceId.get());
        assertNull(MDC.get("traceId"));

        assertEquals(2, listAppender.list.size());
        assertEquals("Incoming Request: GET /api/health", listAppender.list.get(0).getFormattedMessage());

        ILoggingEvent completedEvent = listAppender.list.get(1);
        assertTrue(completedEvent.getFormattedMessage().startsWith("Completed Request: GET /api/health [200] in "));
        Object[] args = completedEvent.getArgumentArray();
        assertNotNull(args);
        long duration = assertInstanceOf(Long.class, args[3]);
        assertTrue(duration >= 0 && duration < 60_000L);
    }

    @Test
    void shouldGenerateCorrelationIdWhenHeaderIsBlank() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/test");
        request.addHeader("X-Correlation-ID", "   ");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcTraceId = new AtomicReference<>();

        FilterChain chain = (req, res) -> mdcTraceId.set(MDC.get("traceId"));

        filter.doFilter(request, response, chain);

        String responseCorrelationId = response.getHeader("X-Correlation-ID");
        assertNotNull(responseCorrelationId);
        assertNotEquals("   ", responseCorrelationId);
        assertDoesNotThrow(() -> UUID.fromString(responseCorrelationId));
        assertEquals(responseCorrelationId, mdcTraceId.get());
        assertNull(MDC.get("traceId"));
    }

    @Test
    void shouldPropagateProvidedCorrelationId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/items");
        request.addHeader("X-Correlation-ID", "custom-trace-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcTraceId = new AtomicReference<>();

        FilterChain chain = (req, res) -> mdcTraceId.set(MDC.get("traceId"));

        filter.doFilter(request, response, chain);

        assertEquals("custom-trace-123", response.getHeader("X-Correlation-ID"));
        assertEquals("custom-trace-123", mdcTraceId.get());
        assertNull(MDC.get("traceId"));
    }

    @Test
    void shouldClearMdcEvenWhenFilterChainThrowsException() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/fail");
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain failingChain = (req, res) -> {
            MDC.put("extraKey", "extraValue");
            throw new ServletException("boom");
        };

        assertThrows(ServletException.class, () -> filter.doFilter(request, response, failingChain));
        assertNull(MDC.get("traceId"));
        assertNull(MDC.get("extraKey"));
    }
}
