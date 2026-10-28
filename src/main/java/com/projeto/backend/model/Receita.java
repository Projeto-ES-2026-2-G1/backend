package com.projeto.backend.model;

import jakarta.persistence.Entity;

@Entity
public class Receita extends Movimentacao {

    public Receita() {
        super(TipoCategoria.ENTRADA);
    }
}
