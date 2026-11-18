package com.projeto.backend.dto;

import java.time.Instant;
import java.util.UUID;

public record UserRegistrationResponse(
        UUID userId,
        String token,
        Instant createdAt
) {
}