package com.projeto.backend.services;

import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.ExpenseResponse;
import com.projeto.backend.model.Context;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ExpenseService {

    ExpenseResponse createExpense(UUID userId, @Valid ExpenseRequest request);

    ExpenseResponse updateExpense(UUID userId, UUID expenseId, @Valid ExpenseRequest request);

    List<ExpenseResponse> getExpenses(UUID userId);

    List<ExpenseResponse> getExpensesByContext(UUID userId, Context context);

    List<ExpenseResponse> getExpensesByPeriod(UUID userId, UUID bankAccountId, LocalDate startDate, LocalDate endDate);

    ExpenseResponse getExpense(UUID userId, UUID expenseId);

    void deleteExpense(UUID userId, UUID expenseId);
}
