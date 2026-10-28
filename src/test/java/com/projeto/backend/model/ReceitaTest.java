package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

class ReceitaTest {

    @Test
    void deveSerEntidadeJpaQueEstendeMovimentacao() {
        assertThat(Receita.class.isAnnotationPresent(Entity.class)).isTrue();
        assertThat(Movimentacao.class.isAssignableFrom(Receita.class)).isTrue();
        assertThat(new Receita().getTipoCategoria()).isEqualTo(TipoCategoria.ENTRADA);
    }
}
