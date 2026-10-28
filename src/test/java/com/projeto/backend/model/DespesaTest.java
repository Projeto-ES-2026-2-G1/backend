package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

class DespesaTest {

    @Test
    void deveSerEntidadeJpaQueEstendeMovimentacaoComFormaPagamento() {
        assertThat(Despesa.class.isAnnotationPresent(Entity.class)).isTrue();
        assertThat(Movimentacao.class.isAssignableFrom(Despesa.class)).isTrue();

        Despesa despesa = new Despesa();
        despesa.setFormaPagamento("PIX");
        assertThat(despesa.getFormaPagamento()).isEqualTo("PIX");
        assertThat(despesa.getTipoCategoria()).isEqualTo(TipoCategoria.SAIDA);
    }
}
