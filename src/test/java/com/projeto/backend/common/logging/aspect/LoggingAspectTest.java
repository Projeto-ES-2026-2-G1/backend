package com.projeto.backend.common.logging.aspect;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.persistence.EntityNotFoundException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoggingAspectTest {

    @Test
    void shouldLogSuccessfulExecution() throws Throwable {
        LoggingAspect aspect = new LoggingAspect();
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);

        when(signature.getDeclaringType()).thenReturn(LoggingAspectTest.class);
        when(signature.getName()).thenReturn("testMethod");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.proceed()).thenReturn("success");

        Object result = aspect.logExecution(joinPoint);

        assertEquals("success", result);
    }

    @Test
    void shouldLogAndRethrowWhenExecutionFails() throws Throwable {
        LoggingAspect aspect = new LoggingAspect();
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);

        when(signature.getDeclaringType()).thenReturn(LoggingAspectTest.class);
        when(signature.getName()).thenReturn("failingMethod");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("Execution failed"));

        assertThrows(IllegalStateException.class, () -> aspect.logExecution(joinPoint));
    }

    @Test
    void shouldLogClientErrorsWithoutStackTrace() throws Throwable {
        LoggingAspect aspect = new LoggingAspect();
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        Logger logger = (Logger) LoggerFactory.getLogger(LoggingAspect.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);

        when(signature.getDeclaringType()).thenReturn(LoggingAspectTest.class);
        when(signature.getName()).thenReturn("clientErrorMethod");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.proceed()).thenThrow(new EntityNotFoundException("User not found"));

        try {
            assertThrows(EntityNotFoundException.class, () -> aspect.logExecution(joinPoint));
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }

        ILoggingEvent failureEvent = appender.list.stream()
                .filter(event -> event.getFormattedMessage().startsWith("Request rejected"))
                .findFirst()
                .orElseThrow();
        assertEquals(Level.WARN, failureEvent.getLevel());
        assertNull(failureEvent.getThrowableProxy());
    }
}
