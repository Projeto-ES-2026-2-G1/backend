package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class ContextoTest {

    @Test
    void deveConterContextoPessoalEEmpresa() {
        assertThat(Contexto.PESSOAL).isNotNull();
        assertThat(Contexto.EMPRESA).isNotNull();
        assertThat(Contexto.PESSOAL).isNotEqualTo(Contexto.EMPRESA);
    }
}
