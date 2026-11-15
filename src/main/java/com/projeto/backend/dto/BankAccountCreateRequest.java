package com.projeto.backend.dto;

import com.projeto.backend.model.Context;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record BankAccountCreateRequest(
    @NotBlank @Size(max = 120) String name,
    @NotBlank @Size(max = 120) String financialInstitution,
    @NotNull Double initialBalance,
    @NotNull Context context,
    @NotNull UUID userId
) {
}