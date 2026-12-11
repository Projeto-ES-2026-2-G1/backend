package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

class ExpenseTest {

    @Test
    void isJpaEntityExtendingFinancialTransactionWithPaymentMethod() {
        assertThat(Expense.class.isAnnotationPresent(Entity.class)).isTrue();
        assertThat(FinancialTransaction.class.isAssignableFrom(Expense.class)).isTrue();

        Expense expense = new Expense();
        expense.setPaymentMethod("PIX");
        assertThat(expense.getPaymentMethod()).isEqualTo("PIX");
    }
}
