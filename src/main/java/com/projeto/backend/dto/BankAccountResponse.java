package com.projeto.backend.dto;

import com.projeto.backend.model.Context;
import java.time.Instant;
import java.util.UUID;

public record BankAccountResponse(
    UUID id,
    String name,
    String financialInstitution,
    Double initialBalance,
    Double currentBalance,
    Instant initialBalanceUpdatedAt,
    Context context,
    UUID userId
) {
}
