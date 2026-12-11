package com.projeto.backend.repository;

import com.projeto.backend.model.Context;
import com.projeto.backend.model.Income;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface IncomeRepository extends JpaRepository<Income, UUID> {

    List<Income> findByBankAccountId(UUID bankAccountId);

        List<Income> findByBankAccount_User_IdOrderByDateDescIdDesc(UUID userId);

        List<Income> findByBankAccount_User_IdAndContextOrderByDateDescIdDesc(UUID userId, Context context);

        List<Income> findByBankAccount_IdAndDateBetweenOrderByDateDescIdDesc(
            UUID bankAccountId, LocalDate startDate, LocalDate endDate);

    Optional<Income> findByIdAndBankAccount_User_Id(UUID id, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Income> findWithLockByIdAndBankAccount_User_Id(UUID id, UUID userId);
}
