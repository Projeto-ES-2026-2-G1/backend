package com.projeto.backend.dto;

import com.projeto.backend.model.Context;
import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BankAccountCreateRequest(
    @NotBlank @Size(max = 120) String name,
    @NotBlank @Size(max = 120) String financialInstitution,
    @NotNull BigDecimal initialBalance,
    @NotNull Context context
) {
}