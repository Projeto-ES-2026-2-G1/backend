package com.projeto.backend.dto;

import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface FinancialTransactionRequest {

    BigDecimal amount();

    LocalDate date();

    String description();

    String category();

    CategoryType categoryType();

    Context context();

    UUID bankAccountId();
}
