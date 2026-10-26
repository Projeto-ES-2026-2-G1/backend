package com.projeto.backend.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ContaFinanceiraTest {

    @Test
    @DisplayName("Deve instanciar ContaFinanceira e validar getters e setters")
    void deveInstanciarContaFinanceira() {
        ContaFinanceira conta = new ContaFinanceira("Investimentos", "XP", new BigDecimal("10000.00"));
        conta.setId(1L);

        assertEquals(1L, conta.getId());
        assertEquals("Investimentos", conta.getNome());
        assertEquals("XP", conta.getInstituicao());
        assertEquals(new BigDecimal("10000.00"), conta.getSaldoInicial());

        conta.setNome("Reserva de Emergência");
        conta.setInstituicao("Inter");
        conta.setSaldoInicial(new BigDecimal("15000.00"));

        assertEquals("Reserva de Emergência", conta.getNome());
        assertEquals("Inter", conta.getInstituicao());
        assertEquals(new BigDecimal("15000.00"), conta.getSaldoInicial());
    }
}

