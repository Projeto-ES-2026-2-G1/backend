package com.projeto.backend.repository;

import com.projeto.backend.model.Context;
import com.projeto.backend.model.Income;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncomeRepository extends JpaRepository<Income, Long> {

    List<Income> findByBankAccountId(UUID bankAccountId);

    List<Income> findByBankAccount_User_IdAndContext(UUID userId, Context context);

    List<Income> findByBankAccount_IdAndDateBetween(UUID bankAccountId, LocalDate startDate, LocalDate endDate);
}
