package com.projeto.backend.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginRequestTest {

    @Test
    void shouldRedactPasswordFromToString() {
        LoginRequest request = new LoginRequest("12345678901", "senha-secreta");

        String text = request.toString();

        assertFalse(text.contains("senha-secreta"));
        assertTrue(text.contains("password=***"));
        assertTrue(text.contains("identifier=12345678901"));
    }
}
