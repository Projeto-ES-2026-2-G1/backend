package com.projeto.backend.repository;

import com.projeto.backend.model.Contexto;
import com.projeto.backend.model.Despesa;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    List<Despesa> findByContaId(Long contaId);

    List<Despesa> findByConta_User_IdAndContexto(UUID userId, Contexto contexto);

    List<Despesa> findByConta_IdAndDataBetween(Long contaId, LocalDate dataInicial, LocalDate dataFinal);
}
