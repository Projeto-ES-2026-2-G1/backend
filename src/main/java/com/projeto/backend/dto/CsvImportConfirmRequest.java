package com.projeto.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CsvImportConfirmRequest(
        @NotNull @Valid List<IncomeRequest> incomes,
        @NotNull @Valid List<ExpenseRequest> expenses
) {
    public CsvImportConfirmRequest {
        incomes = incomes == null ? null : List.copyOf(incomes);
        expenses = expenses == null ? null : List.copyOf(expenses);
    }
}