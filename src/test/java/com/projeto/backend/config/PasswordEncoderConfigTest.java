package com.projeto.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordEncoderConfigTest {

    private final PasswordEncoder passwordEncoder = new PasswordEncoderConfig().passwordEncoder();

    @Test
    void shouldUseBCryptWithCostTen() {
        assertInstanceOf(BCryptPasswordEncoder.class, passwordEncoder);

        String hash = passwordEncoder.encode("senha123");

        assertTrue(hash.startsWith("$2a$10$"));
        assertTrue(passwordEncoder.matches("senha123", hash));
        assertFalse(passwordEncoder.matches("errada", hash));
    }

    @Test
    void shouldRejectPasswordLongerThanSeventyTwoBytes() {
        assertThrows(IllegalArgumentException.class, () -> passwordEncoder.encode("a".repeat(73)));
    }
}
