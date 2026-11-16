package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ContaFinanceiraTest {

    @Test
    void deveCriarContaFinanceiraComTodosOsCampos() {
        ContaFinanceira conta = new ContaFinanceira();
        conta.setNome("Conta Corrente");
        conta.setInstituicao("Banco do Brasil");
        conta.setSaldoInicial(new BigDecimal("1000.00"));
        conta.setContexto(Contexto.EMPRESA);
        User user = new User("12345678901", "Maria Silva", "hash", "maria@example.com", null);
        conta.setUser(user);

        assertThat(conta.getContexto()).isEqualTo(Contexto.EMPRESA);
        assertThat(conta.getUser()).isSameAs(user);
        assertThat(conta.getNome()).isEqualTo("Conta Corrente");
        assertThat(conta.getInstituicao()).isEqualTo("Banco do Brasil");
        assertThat(conta.getSaldoInicial()).isEqualByComparingTo("1000.00");
    }
}
