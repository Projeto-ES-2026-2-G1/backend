package com.projeto.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequest(
        @Pattern(regexp = "^(\\d{11}|\\d{14})$")
        String document,

        @NotBlank
        @Size(max = 120)
        String name,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @NotBlank
        @Email
        @Size(max = 160)
        String email,

        @Size(max = 20)
        String phone
) {
    public UserRegistrationRequest {
        if (document != null) {
            String trimmed = document.trim();
            document = trimmed.isEmpty() ? null : trimmed;
        }
    }
}