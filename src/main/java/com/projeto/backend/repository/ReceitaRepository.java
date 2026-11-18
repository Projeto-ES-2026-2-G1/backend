package com.projeto.backend.repository;

import com.projeto.backend.model.Contexto;
import com.projeto.backend.model.Receita;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    List<Receita> findByContaId(Long contaId);

    List<Receita> findByConta_User_IdAndContexto(UUID userId, Contexto contexto);

    List<Receita> findByConta_IdAndDataBetween(Long contaId, LocalDate dataInicial, LocalDate dataFinal);
}
