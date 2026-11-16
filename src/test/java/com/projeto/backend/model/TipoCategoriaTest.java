package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TipoCategoriaTest {

    @Test
    void deveConterPadraoEPersonalizada() {
        assertThat(TipoCategoria.values()).containsExactly(TipoCategoria.PADRAO, TipoCategoria.PERSONALIZADA);
    }
}
