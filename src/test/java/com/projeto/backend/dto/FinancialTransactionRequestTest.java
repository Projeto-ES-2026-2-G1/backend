package com.projeto.backend.dto;

import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinancialTransactionRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.01", "150", "99999999.99"})
    void shouldAcceptValidAmount(String amount) {
        assertTrue(invalidFields(new BigDecimal(amount), LocalDate.now(), "Description", "Outros").isEmpty());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-10.00", "10.999", "100000000.00"})
    void shouldRejectInvalidAmount(BigDecimal amount) {
        assertEquals(Set.of("amount"), invalidFields(amount, LocalDate.now(), "Description", "Outros"));
    }

    @Test
    void shouldRejectFutureDate() {
        assertEquals(
                Set.of("date"),
                invalidFields(BigDecimal.TEN, LocalDate.now().plusDays(2), "Description", "Outros"));
    }

    @Test
    void shouldRejectMissingDate() {
        assertEquals(Set.of("date"), invalidFields(BigDecimal.TEN, null, "Description", "Outros"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldRejectBlankTexts(String text) {
        assertEquals(
                Set.of("description", "category"),
                invalidFields(BigDecimal.TEN, LocalDate.now(), text, text));
    }

    @Test
    void shouldRespectTextLimits() {
        assertTrue(invalidFields(BigDecimal.TEN, LocalDate.now(), "a".repeat(100), "a".repeat(50)).isEmpty());
        assertEquals(
                Set.of("description", "category"),
                invalidFields(BigDecimal.TEN, LocalDate.now(), "a".repeat(101), "a".repeat(51)));
    }

    @Test
    void shouldRequireCategoryTypeContextAndBankAccount() {
        Set<String> expected = Set.of("categoryType", "context", "bankAccountId");

        assertEquals(expected, fieldsOf(validator.validate(new IncomeRequest(
                BigDecimal.TEN, LocalDate.now(), "Description", "Outros", null, null, null))));
        assertEquals(expected, fieldsOf(validator.validate(new ExpenseRequest(
                BigDecimal.TEN, LocalDate.now(), "Description", "Outros", null, null, null, "PIX"))));
    }

    @Test
    void shouldLimitPaymentMethodAndKeepItOptional() {
        assertTrue(fieldsOf(validator.validate(expense(null))).isEmpty());
        assertTrue(fieldsOf(validator.validate(expense("a".repeat(20)))).isEmpty());
        assertEquals(Set.of("paymentMethod"), fieldsOf(validator.validate(expense("a".repeat(21)))));
    }

    private Set<String> invalidFields(BigDecimal amount, LocalDate date, String description, String category) {
        Set<String> incomeFields = fieldsOf(validator.validate(new IncomeRequest(
                amount, date, description, category,
                CategoryType.STANDARD, Context.PERSONAL, UUID.randomUUID())));
        Set<String> expenseFields = fieldsOf(validator.validate(new ExpenseRequest(
                amount, date, description, category,
                CategoryType.STANDARD, Context.PERSONAL, UUID.randomUUID(), "PIX")));

        assertEquals(incomeFields, expenseFields);
        return incomeFields;
    }

    private ExpenseRequest expense(String paymentMethod) {
        return new ExpenseRequest(
                BigDecimal.TEN, LocalDate.now(), "Description", "Outros",
                CategoryType.STANDARD, Context.PERSONAL, UUID.randomUUID(), paymentMethod);
    }

    private <T> Set<String> fieldsOf(Set<ConstraintViolation<T>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
