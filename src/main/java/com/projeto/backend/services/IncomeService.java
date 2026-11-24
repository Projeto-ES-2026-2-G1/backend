package com.projeto.backend.services;

import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.dto.IncomeResponse;
import com.projeto.backend.model.Context;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface IncomeService {

    IncomeResponse createIncome(UUID userId, @Valid IncomeRequest request);

    IncomeResponse updateIncome(UUID userId, UUID incomeId, @Valid IncomeRequest request);

    List<IncomeResponse> getIncomes(UUID userId);

    List<IncomeResponse> getIncomesByContext(UUID userId, Context context);

    List<IncomeResponse> getIncomesByPeriod(UUID userId, UUID bankAccountId, LocalDate startDate, LocalDate endDate);

    IncomeResponse getIncome(UUID userId, UUID incomeId);

    void deleteIncome(UUID userId, UUID incomeId);
}
