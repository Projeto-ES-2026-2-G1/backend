package com.projeto.backend.dto;

import com.projeto.backend.model.Context;
import com.projeto.backend.model.TransactionType;
import java.time.LocalDate;
import java.util.UUID;

public record DashboardQuery(
        LocalDate startDate,
        LocalDate endDate,
        Context context,
        TransactionType type,
        String category,
        UUID bankAccountId) {
}
