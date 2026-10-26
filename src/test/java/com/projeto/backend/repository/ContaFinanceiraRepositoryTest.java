package com.projeto.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import com.projeto.backend.model.ContaFinanceira;

@DataJpaTest
class ContaFinanceiraRepositoryTest {

    @Autowired
    private ContaFinanceiraRepository contaFinanceiraRepository;

    @Test
    void deveSalvarBuscarERemoverContaFinanceira() {
        ContaFinanceira conta = new ContaFinanceira();
        conta.setNome("Conta Corrente");
        conta.setInstituicao("Banco do Brasil");
        conta.setSaldoInicial(new BigDecimal("1000.00"));

        ContaFinanceira salva = contaFinanceiraRepository.save(conta);

        assertThat(salva.getId()).isNotNull();

        ContaFinanceira buscada = contaFinanceiraRepository.findById(salva.getId()).orElse(null);
        assertThat(buscada).isNotNull();
        assertThat(buscada.getNome()).isEqualTo("Conta Corrente");

        contaFinanceiraRepository.delete(buscada);
        assertThat(contaFinanceiraRepository.findById(salva.getId())).isEmpty();
    }
}
