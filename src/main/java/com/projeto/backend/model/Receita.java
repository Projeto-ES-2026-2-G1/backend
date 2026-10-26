package com.projeto.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "receitas")
public class Receita extends Movimentacao {

    public Receita() {
        super();
    }

    public Receita(Long id, BigDecimal valor, LocalDate data, String descricao,
                   String categoria, CategoriaMovimentacao tipoCategoria,
                   Contexto contexto, ContaFinanceira conta) {
        super(id, valor, data, descricao, categoria, tipoCategoria, contexto, conta);
    }

    public Receita(BigDecimal valor, LocalDate data, String descricao,
                   String categoria, CategoriaMovimentacao tipoCategoria,
                   Contexto contexto, ContaFinanceira conta) {
        super(null, valor, data, descricao, categoria, tipoCategoria, contexto, conta);
    }
}
