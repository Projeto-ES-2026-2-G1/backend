package com.projeto.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record AccessTokenRedeemRequest(@NotBlank String token) {
}
