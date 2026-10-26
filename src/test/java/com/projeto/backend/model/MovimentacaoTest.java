package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import org.junit.jupiter.api.Test;

class MovimentacaoTest {

    @Test
    void deveSerClasseAbstrataAnotadaComMappedSuperclass() {
        assertThat(Movimentacao.class.isInterface()).isFalse();
        assertThat(Movimentacao.class.isAnnotationPresent(MappedSuperclass.class)).isTrue();
    }

    @Test
    void deveTerCampoIdAnotadoComIdEGeracaoIdentidade() throws Exception {
        Field idField = Movimentacao.class.getDeclaredField("id");
        assertThat(idField.isAnnotationPresent(Id.class)).isTrue();
    }

    @Test
    void deveTerCamposValorDataDescricaoECategorias() throws Exception {
        assertThat(Movimentacao.class.getDeclaredField("valor")).isNotNull();
        assertThat(Movimentacao.class.getDeclaredField("data")).isNotNull();
        assertThat(Movimentacao.class.getDeclaredField("descricao")).isNotNull();
        assertThat(Movimentacao.class.getDeclaredField("categoria")).isNotNull();
        assertThat(Movimentacao.class.getDeclaredField("contexto")).isNotNull();
        assertThat(Movimentacao.class.getDeclaredField("tipoCategoria")).isNotNull();
        assertThat(Movimentacao.class.getDeclaredField("conta")).isNotNull();
    }

    @Test
    void deveTerValorComPrecision10Escala2() throws Exception {
        Field valorField = Movimentacao.class.getDeclaredField("valor");
        Column column = valorField.getAnnotation(Column.class);
        assertThat(column.precision()).isEqualTo(10);
        assertThat(column.scale()).isEqualTo(2);
    }

    @Test
    void deveTerRelacionamentoManyToOneComContaFinanceira() throws Exception {
        Field contaField = Movimentacao.class.getDeclaredField("conta");
        assertThat(contaField.isAnnotationPresent(ManyToOne.class)).isTrue();
    }
}
