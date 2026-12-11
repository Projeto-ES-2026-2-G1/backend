package com.projeto.backend.exception;

import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void shouldReturnUnprocessableEntityForBusinessRuleViolation() {
        ResponseEntity<Map<String, String>> response =
                handler.handleBusinessRule(new BusinessRuleException("Category is not available"));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
        assertEquals(Map.of("error", "Category is not available"), response.getBody());
    }

    @Test
    void shouldReturnBadRequestForConstraintViolation() {
        ResponseEntity<Map<String, String>> response =
                handler.handleConstraintViolation(new ConstraintViolationException(Set.of()));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("error", "Request validation failed"), response.getBody());
    }
}
