package com.projeto.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "despesas")
public class Despesa extends Movimentacao {

    @Column(name = "forma_pagamento", length = 30)
    private String formaPagamento;

    public Despesa() {
        super();
    }

    public Despesa(Long id, BigDecimal valor, LocalDate data, String descricao,
                   String categoria, CategoriaMovimentacao tipoCategoria,
                   Contexto contexto, ContaFinanceira conta, String formaPagamento) {
        super(id, valor, data, descricao, categoria, tipoCategoria, contexto, conta);
        this.formaPagamento = formaPagamento;
    }

    public Despesa(BigDecimal valor, LocalDate data, String descricao,
                   String categoria, CategoriaMovimentacao tipoCategoria,
                   Contexto contexto, ContaFinanceira conta, String formaPagamento) {
        super(null, valor, data, descricao, categoria, tipoCategoria, contexto, conta);
        this.formaPagamento = formaPagamento;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }
}
