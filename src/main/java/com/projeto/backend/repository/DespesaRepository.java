package com.projeto.backend.repository;

import com.projeto.backend.model.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {

    List<Despesa> findByContaId(Long contaId);

    List<Despesa> findByContexto(com.projeto.backend.model.ContextoContexto contexto);

    @Query("SELECT d FROM Despesa d WHERE d.data BETWEEN :dataInicial AND :dataFinal")
    List<Despesa> findByDataBetween(@Param("dataInicial") LocalDate dataInicial,
                                    @Param("dataFinal") LocalDate dataFinal);
}
