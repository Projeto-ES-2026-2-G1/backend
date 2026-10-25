package com.projeto.backend.exception;

public class DuplicateCnpjException extends RuntimeException {

    public DuplicateCnpjException(String cnpj) {
        super("A company with CNPJ " + cnpj + " already exists");
    }
}
