package com.projeto.backend.dto;

import com.projeto.backend.model.Context;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BankAccountResponse(
    UUID id,
    String name,
    String financialInstitution,
    BigDecimal initialBalance,
    BigDecimal currentBalance,
    Instant initialBalanceUpdatedAt,
    Context context,
    UUID userId
) {
}
