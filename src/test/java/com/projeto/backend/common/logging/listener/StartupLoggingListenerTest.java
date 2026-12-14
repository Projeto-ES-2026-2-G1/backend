package com.projeto.backend.common.logging.listener;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class StartupLoggingListenerTest {

    private static final long BYTES_PER_MB = 1024L * 1024L;

    private Logger listenerLogger;
    private ListAppender<ILoggingEvent> listAppender;

    @BeforeEach
    void setUp() {
        org.slf4j.Logger slf4jLogger = LoggerFactory.getLogger(StartupLoggingListener.class);
        if (!(slf4jLogger instanceof Logger logbackLogger)) {
            throw new IllegalStateException("Expected Logback logger");
        }
        listenerLogger = logbackLogger;
        listAppender = new ListAppender<>();
        listAppender.start();
        listenerLogger.addAppender(listAppender);
    }

    @AfterEach
    void tearDown() {
        listenerLogger.detachAppender(listAppender);
        listAppender.stop();
    }

    @Test
    void shouldLogWhenNoActiveProfilesConfigured() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("spring.application.name", "test-service");
        environment.setProperty("server.port", "8080");

        StartupLoggingListener listener = new StartupLoggingListener(environment);
        listener.onApplicationEvent(mock(ApplicationReadyEvent.class));

        List<ILoggingEvent> events = listAppender.list;
        assertEquals(4, events.size());
        assertEquals("Application 'test-service' is ready.", events.get(0).getFormattedMessage());
        assertEquals("Profile(s): [default] | Port: 8080", events.get(1).getFormattedMessage());
        assertTrue(events.get(2).getFormattedMessage().startsWith("JVM: "));

        Object[] heapArgs = events.get(3).getArgumentArray();
        assertNotNull(heapArgs);
        long heapUsedMb = assertInstanceOf(Long.class, heapArgs[0]);
        long heapMaxMb = assertInstanceOf(Long.class, heapArgs[1]);
        long uptimeMs = assertInstanceOf(Long.class, heapArgs[2]);
        assertTrue(heapUsedMb >= 0 && heapUsedMb < BYTES_PER_MB);
        assertTrue(heapMaxMb >= 0 && heapMaxMb < BYTES_PER_MB);
        assertTrue(uptimeMs >= 0);
    }

    @Test
    void shouldLogWhenActiveProfilesConfigured() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("prod", "k8s");
        environment.setProperty("spring.application.name", "test-service");
        environment.setProperty("server.port", "9090");

        StartupLoggingListener listener = new StartupLoggingListener(environment);
        listener.onApplicationEvent(mock(ApplicationReadyEvent.class));

        List<ILoggingEvent> events = listAppender.list;
        assertEquals(4, events.size());
        assertEquals("Application 'test-service' is ready.", events.get(0).getFormattedMessage());
        assertEquals("Profile(s): [prod, k8s] | Port: 9090", events.get(1).getFormattedMessage());
    }
}
