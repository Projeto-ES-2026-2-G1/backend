package com.projeto.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Expense extends FinancialTransaction {

    @Column(length = 20)
    private String paymentMethod;

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
