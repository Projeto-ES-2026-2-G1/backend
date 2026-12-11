package com.projeto.backend.common.logging.aspect;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.projeto.backend.exception.DuplicateCnpjException;
import com.projeto.backend.exception.InvalidAccessTokenException;
import jakarta.persistence.EntityNotFoundException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoggingAspectTest {

    static class CustomErrorResponseException extends RuntimeException implements ErrorResponse {
        private final HttpStatusCode statusCode;

        public CustomErrorResponseException(HttpStatusCode statusCode) {
            this.statusCode = statusCode;
        }

        @Override
        public HttpStatusCode getStatusCode() {
            return statusCode;
        }

        @Override
        public ProblemDetail getBody() {
            return ProblemDetail.forStatus(statusCode);
        }
    }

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
    void shouldLogAndRethrowWhenExecutionFailsNonClientError() throws Throwable {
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
    void shouldLogEntityNotFoundAsClientError() throws Throwable {
        testClientErrorLogging(new EntityNotFoundException("User not found"), Level.WARN);
    }

    @Test
    void shouldLogDuplicateCnpjAsClientError() throws Throwable {
        testClientErrorLogging(new DuplicateCnpjException("CNPJ already exists"), Level.WARN);
    }

    @Test
    void shouldLogInvalidAccessTokenAsClientError() throws Throwable {
        testClientErrorLogging(new InvalidAccessTokenException(), Level.WARN);
    }

    @Test
    void shouldLog4xxErrorResponseAsClientError() throws Throwable {
        testClientErrorLogging(new CustomErrorResponseException(HttpStatus.BAD_REQUEST), Level.WARN);
    }

    @Test
    void shouldLogWrappedClientErrorAsClientError() throws Throwable {
        Exception wrapped = new RuntimeException("Wrapper", new DuplicateCnpjException("CNPJ"));
        testClientErrorLogging(wrapped, Level.WARN);
    }

    @Test
    void shouldLogNon4xxErrorResponseAsServerError() throws Throwable {
        testClientErrorLogging(new CustomErrorResponseException(HttpStatus.INTERNAL_SERVER_ERROR), Level.ERROR);
    }

    private void testClientErrorLogging(Throwable exceptionToThrow, Level expectedLevel) throws Throwable {
        LoggingAspect aspect = new LoggingAspect();
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        Logger logger = (Logger) LoggerFactory.getLogger(LoggingAspect.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);

        when(signature.getDeclaringType()).thenReturn(LoggingAspectTest.class);
        when(signature.getName()).thenReturn("errorMethod");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.proceed()).thenThrow(exceptionToThrow);

        try {
            assertThrows(Throwable.class, () -> aspect.logExecution(joinPoint));
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }

        String expectedLogPrefix = expectedLevel == Level.WARN ? "Request rejected" : "Failed";
        ILoggingEvent failureEvent = appender.list.stream()
                .filter(event -> event.getFormattedMessage().startsWith(expectedLogPrefix))
                .findFirst()
                .orElseThrow();
        assertEquals(expectedLevel, failureEvent.getLevel());
        if (expectedLevel == Level.WARN) {
            assertNull(failureEvent.getThrowableProxy());
        }
    }
}
