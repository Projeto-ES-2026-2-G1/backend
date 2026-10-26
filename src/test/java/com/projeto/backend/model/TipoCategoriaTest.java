package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class TipoCategoriaTest {

    @Test
    void deveConterEntradaESaida() {
        assertThat(TipoCategoria.ENTRADA).isNotNull();
        assertThat(TipoCategoria.SAIDA).isNotNull();
        assertThat(TipoCategoria.ENTRADA).isNotEqualTo(TipoCategoria.SAIDA);
    }
}
