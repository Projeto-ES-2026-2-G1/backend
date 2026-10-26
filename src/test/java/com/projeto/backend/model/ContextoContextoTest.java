package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class ContextoContextoTest {

    @Test
    void deveConterContextoPessoalEEmpresa() {
        assertThat(ContextoContexto.PESSOAL).isNotNull();
        assertThat(ContextoContexto.EMPRESA).isNotNull();
        assertThat(ContextoContexto.PESSOAL).isNotEqualTo(ContextoContexto.EMPRESA);
    }
}
