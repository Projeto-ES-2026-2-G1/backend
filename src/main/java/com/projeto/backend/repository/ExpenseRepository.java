package com.projeto.backend.repository;

import com.projeto.backend.model.Context;
import com.projeto.backend.model.Expense;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByBankAccountId(UUID bankAccountId);

    List<Expense> findByBankAccount_User_IdAndContext(UUID userId, Context context);

    List<Expense> findByBankAccount_IdAndDateBetween(UUID bankAccountId, LocalDate startDate, LocalDate endDate);
}
