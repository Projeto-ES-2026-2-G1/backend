package com.projeto.backend.repository;

import com.projeto.backend.model.Receita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    List<Receita> findByContaId(Long contaId);

    List<Receita> findByContexto(com.projeto.backend.model.ContextoContexto contexto);

    @Query("SELECT r FROM Receita r WHERE r.data BETWEEN :dataInicial AND :dataFinal")
    List<Receita> findByDataBetween(@Param("dataInicial") LocalDate dataInicial,
                                    @Param("dataFinal") LocalDate dataFinal);
}
