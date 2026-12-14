package com.projeto.backend.dto;

import com.projeto.backend.model.Context;
import com.projeto.backend.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public record DashboardResponse(
        Period period,
        Balances balances,
        Summary summary,
        Withdrawals withdrawals,
        List<CategoryTotal> categories,
        List<MonthlyFlow> cashFlow,
        List<RecentTransaction> recentTransactions) {

    public DashboardResponse {
        categories = categories == null ? null : List.copyOf(categories);
        cashFlow = cashFlow == null ? null : List.copyOf(cashFlow);
        recentTransactions = recentTransactions == null ? null : List.copyOf(recentTransactions);
    }

    public record Period(LocalDate startDate, LocalDate endDate) {
    }

    public record Balances(BigDecimal company, BigDecimal personal, BigDecimal total) {
    }

    public record Summary(BigDecimal income, BigDecimal expense, BigDecimal result) {
    }

    public record Withdrawals(BigDecimal total, long count) {
    }

    public record CategoryTotal(TransactionType type, Context context, String category, BigDecimal total) {
    }

    public record MonthlyFlow(YearMonth month, BigDecimal income, BigDecimal expense) {
    }

    public record RecentTransaction(
            UUID id,
            TransactionType type,
            LocalDate date,
            String description,
            String category,
            Context context,
            BigDecimal amount,
            UUID bankAccountId) {
    }
}
