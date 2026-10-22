package com.projeto.backend.dto;

import java.time.Instant;

public record AccessTokenIssueResponse(String token, Instant createdAt) {
}
