package com.projeto.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import com.projeto.backend.model.Receita;

@DataJpaTest
class ReceitaRepositoryTest {

    @Autowired
    private ReceitaRepository receitaRepository;

    @Test
    void deveSalvarBuscarERemoverReceita() {
        Receita receita = new Receita();
        receita.setValor(new BigDecimal("500.00"));
        receita.setData(LocalDate.of(2026, 1, 10));
        receita.setDescricao("Freelance");

        Receita salva = receitaRepository.save(receita);

        assertThat(salva.getId()).isNotNull();

        Receita buscada = receitaRepository.findById(salva.getId()).orElse(null);
        assertThat(buscada).isNotNull();
        assertThat(buscada.getDescricao()).isEqualTo("Freelance");

        receitaRepository.delete(buscada);
        assertThat(receitaRepository.findById(salva.getId())).isEmpty();
    }
}
