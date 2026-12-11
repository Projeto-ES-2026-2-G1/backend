package com.projeto.backend.repository;

import com.projeto.backend.model.BankAccount;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface BankAccountRepository extends JpaRepository<BankAccount, UUID> {

    List<BankAccount> findAllByUser_Id(UUID userId);

    Optional<BankAccount> findByIdAndUser_Id(UUID id, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<BankAccount> findWithLockByIdInAndUser_IdOrderById(Collection<UUID> ids, UUID userId);
}
