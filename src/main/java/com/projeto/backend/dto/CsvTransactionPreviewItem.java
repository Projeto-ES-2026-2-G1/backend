package com.projeto.backend.dto;

import com.projeto.backend.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CsvTransactionPreviewItem(
        LocalDate date,
        String description,
        BigDecimal amount,
        TransactionType type,
        boolean isValid,
        String errorMessage
) {
}