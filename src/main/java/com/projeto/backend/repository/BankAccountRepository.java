package com.projeto.backend.repository;

import com.projeto.backend.model.BankAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, UUID> {

    List<BankAccount> findAllByUser_Id(UUID userId);

    Optional<BankAccount> findByIdAndUser_Id(UUID id, UUID userId);
    
}
