package com.projeto.backend.repository;

import com.projeto.backend.model.Context;
import com.projeto.backend.model.Expense;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {

    List<Expense> findByBankAccountId(UUID bankAccountId);

        List<Expense> findByBankAccount_User_IdOrderByDateDescIdDesc(UUID userId);

        List<Expense> findByBankAccount_User_IdAndContextOrderByDateDescIdDesc(UUID userId, Context context);

        List<Expense> findByBankAccount_IdAndDateBetweenOrderByDateDescIdDesc(
            UUID bankAccountId, LocalDate startDate, LocalDate endDate);

    Optional<Expense> findByIdAndBankAccount_User_Id(UUID id, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Expense> findWithLockByIdAndBankAccount_User_Id(UUID id, UUID userId);
}
