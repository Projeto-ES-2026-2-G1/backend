package com.projeto.backend.dto;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String document,
        String name,
        String email,
        String phone,
        Instant createdAt,
        Instant updatedAt
) {
}