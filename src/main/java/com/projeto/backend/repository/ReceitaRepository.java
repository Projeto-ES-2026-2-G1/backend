package com.projeto.backend.repository;

import com.projeto.backend.model.Contexto;
import com.projeto.backend.model.Receita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    List<Receita> findByContaId(Long contaId);

    List<Receita> findByContexto(Contexto contexto);

    List<Receita> findByDataBetween(LocalDate inicio, LocalDate fim);
}
