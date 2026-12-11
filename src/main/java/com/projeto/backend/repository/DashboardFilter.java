package com.projeto.backend.repository;

import com.projeto.backend.model.Context;
import com.projeto.backend.model.TransactionType;
import java.time.LocalDate;
import java.util.UUID;

public record DashboardFilter(
        UUID userId,
        LocalDate startDate,
        LocalDate endDate,
        Context context,
        TransactionType type,
        String category,
        UUID bankAccountId) {
}
