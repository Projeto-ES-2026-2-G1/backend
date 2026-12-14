package com.projeto.backend.common.logging.aspect;

import com.projeto.backend.exception.DuplicateCnpjException;
import com.projeto.backend.exception.InvalidAccessTokenException;
import jakarta.persistence.EntityNotFoundException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponse;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("@annotation(com.projeto.backend.common.logging.aspect.Loggable) "
            + "|| @within(com.projeto.backend.common.logging.aspect.Loggable)")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        long start = System.currentTimeMillis();

        logger.debug("Executing {}.{}()", className, methodName);

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - start;
            logger.info("Executed {}.{}() in {}ms", className, methodName, executionTime);
            return result;
        } catch (Throwable ex) {
            long executionTime = System.currentTimeMillis() - start;
            if (isClientError(ex)) {
                logger.warn("Request rejected in {}.{}() after {}ms: {}",
                        className, methodName, executionTime, ex.getMessage());
            } else {
                logger.error("Failed {}.{}() after {}ms: {}",
                        className, methodName, executionTime, ex.getMessage(), ex);
            }
            throw ex;
        }
    }

    private boolean isClientError(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof EntityNotFoundException
                    || cause instanceof DuplicateCnpjException
                    || cause instanceof InvalidAccessTokenException
                    || (cause instanceof ErrorResponse errorResponse
                            && errorResponse.getStatusCode().is4xxClientError())) {
                return true;
            }
        }
        return false;
    }
}
