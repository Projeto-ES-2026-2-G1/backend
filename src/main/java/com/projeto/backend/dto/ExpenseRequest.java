package com.projeto.backend.dto;

import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseRequest(
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal amount,
        @NotNull @PastOrPresent LocalDate date,
        @NotBlank @Size(max = 100) String description,
        @NotBlank @Size(max = 50) String category,
        @NotNull CategoryType categoryType,
        @NotNull Context context,
        @NotNull UUID bankAccountId,
        @Size(max = 20) String paymentMethod
) implements FinancialTransactionRequest {
}
