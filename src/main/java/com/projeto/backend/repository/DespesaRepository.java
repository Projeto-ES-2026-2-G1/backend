package com.projeto.backend.repository;

import com.projeto.backend.model.Contexto;
import com.projeto.backend.model.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    List<Despesa> findByContaId(Long contaId);

    List<Despesa> findByContexto(Contexto contexto);

    List<Despesa> findByDataBetween(LocalDate inicio, LocalDate fim);
}
