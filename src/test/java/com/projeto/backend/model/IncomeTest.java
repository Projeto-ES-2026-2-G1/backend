package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

class IncomeTest {

    @Test
    void isJpaEntityExtendingFinancialTransaction() {
        assertThat(Income.class.isAnnotationPresent(Entity.class)).isTrue();
        assertThat(FinancialTransaction.class.isAssignableFrom(Income.class)).isTrue();
    }
}
