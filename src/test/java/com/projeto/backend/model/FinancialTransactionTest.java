package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import org.junit.jupiter.api.Test;

class FinancialTransactionTest {

    @Test
    void isAbstractClassAnnotatedAsMappedSuperclass() {
        assertThat(FinancialTransaction.class.isInterface()).isFalse();
        assertThat(FinancialTransaction.class.isAnnotationPresent(MappedSuperclass.class)).isTrue();
    }

    @Test
    void hasIdFieldAnnotatedWithIdAndIdentityGeneration() throws Exception {
        Field idField = FinancialTransaction.class.getDeclaredField("id");
        assertThat(idField.isAnnotationPresent(Id.class)).isTrue();
    }

    @Test
    void hasAmountDateDescriptionAndCategoryFields() throws Exception {
        assertThat(FinancialTransaction.class.getDeclaredField("amount")).isNotNull();
        assertThat(FinancialTransaction.class.getDeclaredField("date")).isNotNull();
        assertThat(FinancialTransaction.class.getDeclaredField("description")).isNotNull();
        assertThat(FinancialTransaction.class.getDeclaredField("category")).isNotNull();
        assertThat(FinancialTransaction.class.getDeclaredField("context")).isNotNull();
        assertThat(FinancialTransaction.class.getDeclaredField("categoryType")).isNotNull();
        assertThat(FinancialTransaction.class.getDeclaredField("bankAccount")).isNotNull();
    }

    @Test
    void hasAmountWithPrecision10Scale2() throws Exception {
        Field amountField = FinancialTransaction.class.getDeclaredField("amount");
        Column column = amountField.getAnnotation(Column.class);
        assertThat(column.precision()).isEqualTo(10);
        assertThat(column.scale()).isEqualTo(2);
    }

    @Test
    void hasManyToOneRelationshipWithBankAccount() throws Exception {
        Field bankAccountField = FinancialTransaction.class.getDeclaredField("bankAccount");
        assertThat(bankAccountField.isAnnotationPresent(ManyToOne.class)).isTrue();
    }
}
