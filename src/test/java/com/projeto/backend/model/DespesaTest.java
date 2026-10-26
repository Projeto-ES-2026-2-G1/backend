package com.projeto.backend.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DespesaTest {

    @Test
    @DisplayName("Deve instanciar uma Despesa com todos os campos e forma de pagamento")
    void deveInstanciarDespesaComCamposCompletos() {
        ContaFinanceira conta = new ContaFinanceira(1L, "Conta PJ", "Itaú", new BigDecimal("5000.00"));
        LocalDate data = LocalDate.of(2026, 10, 26);
        BigDecimal valor = new BigDecimal("320.00");

        Despesa despesa = new Despesa(
                5L,
                valor,
                data,
                "Compra de Material de Escritório",
                "Material",
                CategoriaMovimentacao.PADRAO,
                Contexto.EMPRESA,
                conta,
                "CARTAO_CREDITO"
        );

        assertEquals(5L, despesa.getId());
        assertEquals(valor, despesa.getValor());
        assertEquals(data, despesa.getData());
        assertEquals("Compra de Material de Escritório", despesa.getDescricao());
        assertEquals("Material", despesa.getCategoria());
        assertEquals(CategoriaMovimentacao.PADRAO, despesa.getTipoCategoria());
        assertEquals(Contexto.EMPRESA, despesa.getContexto());
        assertEquals(conta, despesa.getConta());
        assertEquals("CARTAO_CREDITO", despesa.getFormaPagamento());
    }

    @Test
    @DisplayName("Deve atualizar valores de Despesa através dos setters")
    void deveAtualizarCamposViaSetters() {
        Despesa despesa = new Despesa();
        despesa.setId(12L);
        despesa.setValor(new BigDecimal("45.90"));
        despesa.setData(LocalDate.now());
        despesa.setDescricao("Almoço executivo");
        despesa.setCategoria("Alimentação");
        despesa.setTipoCategoria(CategoriaMovimentacao.PADRAO);
        despesa.setContexto(Contexto.PESSOAL);
        despesa.setFormaPagamento("PIX");

        assertEquals(12L, despesa.getId());
        assertEquals(new BigDecimal("45.90"), despesa.getValor());
        assertEquals("Almoço executivo", despesa.getDescricao());
        assertEquals("Alimentação", despesa.getCategoria());
        assertEquals(CategoriaMovimentacao.PADRAO, despesa.getTipoCategoria());
        assertEquals(Contexto.PESSOAL, despesa.getContexto());
        assertEquals("PIX", despesa.getFormaPagamento());
    }
}

