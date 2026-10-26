package com.projeto.backend.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReceitaTest {

    @Test
    @DisplayName("Deve instanciar uma Receita com todos os campos corretamente")
    void deveInstanciarReceitaComCamposCompletos() {
        ContaFinanceira conta = new ContaFinanceira(1L, "Conta Corrente", "Banco do Brasil", new BigDecimal("1000.00"));
        LocalDate data = LocalDate.of(2026, 10, 26);
        BigDecimal valor = new BigDecimal("2500.50");

        Receita receita = new Receita(
                10L,
                valor,
                data,
                "Salário Mensal",
                "Salário",
                CategoriaMovimentacao.PADRAO,
                Contexto.PESSOAL,
                conta
        );

        assertEquals(10L, receita.getId());
        assertEquals(valor, receita.getValor());
        assertEquals(data, receita.getData());
        assertEquals("Salário Mensal", receita.getDescricao());
        assertEquals("Salário", receita.getCategoria());
        assertEquals(CategoriaMovimentacao.PADRAO, receita.getTipoCategoria());
        assertEquals(Contexto.PESSOAL, receita.getContexto());
        assertEquals(conta, receita.getConta());
    }

    @Test
    @DisplayName("Deve atualizar valores de Receita através dos setters")
    void deveAtualizarCamposViaSetters() {
        Receita receita = new Receita();
        ContaFinanceira conta = new ContaFinanceira();
        conta.setNome("Nubank");

        receita.setId(20L);
        receita.setValor(new BigDecimal("150.00"));
        receita.setData(LocalDate.now());
        receita.setDescricao("Consultoria Freelance");
        receita.setCategoria("Serviços");
        receita.setTipoCategoria(CategoriaMovimentacao.PERSONALIZADA);
        receita.setContexto(Contexto.EMPRESA);
        receita.setConta(conta);

        assertEquals(20L, receita.getId());
        assertEquals(new BigDecimal("150.00"), receita.getValor());
        assertEquals("Consultoria Freelance", receita.getDescricao());
        assertEquals("Serviços", receita.getCategoria());
        assertEquals(CategoriaMovimentacao.PERSONALIZADA, receita.getTipoCategoria());
        assertEquals(Contexto.EMPRESA, receita.getContexto());
        assertEquals("Nubank", receita.getConta().getNome());
    }

    @Test
    @DisplayName("Deve verificar equals e hashCode baseados no ID")
    void deveVerificarEqualsEHashCode() {
        Receita r1 = new Receita();
        r1.setId(1L);

        Receita r2 = new Receita();
        r2.setId(1L);

        Receita r3 = new Receita();
        r3.setId(2L);

        assertEquals(r1, r2);
        assertNotEquals(r1, r3);
        assertEquals(r1.hashCode(), r2.hashCode());
    }
}

