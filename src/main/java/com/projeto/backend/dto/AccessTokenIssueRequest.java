package com.projeto.backend.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AccessTokenIssueRequest(@NotNull UUID userId) {
}
