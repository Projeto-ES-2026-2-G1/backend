package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class CategoriaMovimentacaoTest {

    @Test
    void deveConterCategoriaPadraoEPersonalizada() {
        assertThat(CategoriaMovimentacao.PADRAO).isNotNull();
        assertThat(CategoriaMovimentacao.PERSONALIZADA).isNotNull();
        assertThat(CategoriaMovimentacao.PADRAO).isNotEqualTo(CategoriaMovimentacao.PERSONALIZADA);
    }
}
