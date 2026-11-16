package com.projeto.backend.repository;

import com.projeto.backend.model.ContaFinanceira;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContaFinanceiraRepository extends JpaRepository<ContaFinanceira, Long> {

    List<ContaFinanceira> findAllByUser_Id(UUID userId);

    Optional<ContaFinanceira> findByIdAndUser_Id(Long id, UUID userId);
}
