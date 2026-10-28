package com.projeto.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Despesa extends Movimentacao {

    @Column(length = 20)
    private String formaPagamento;

    public Despesa() {
        super(TipoCategoria.SAIDA);
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }
}
