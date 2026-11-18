package com.projeto.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.Expense;
import com.projeto.backend.model.User;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ExpenseRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private UserRepository userRepository;

    private BankAccount bankAccount;

    @BeforeEach
    void setUp() {
        User user = userRepository.saveAndFlush(new User("12345678901", "Mary Smith", "hash", "mary@example.com", null));
        bankAccount = bankAccountRepository.saveAndFlush(
                new BankAccount("Checking account", "Example Bank", 1000.0, Context.PERSONAL, user));
    }

    private Expense saveExpense() {
        Expense expense = new Expense();
        expense.setAmount(new BigDecimal("150.00"));
        expense.setDate(LocalDate.of(2026, 1, 15));
        expense.setDescription("Grocery store");
        expense.setCategory("Groceries");
        expense.setCategoryType(CategoryType.STANDARD);
        expense.setContext(Context.PERSONAL);
        expense.setPaymentMethod("PIX");
        expense.setBankAccount(bankAccount);
        return expenseRepository.saveAndFlush(expense);
    }

    @Test
    void savesFindsAndDeletesExpense() {
        Expense saved = saveExpense();

        assertThat(saved.getId()).isNotNull();

        Expense found = expenseRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getDescription()).isEqualTo("Grocery store");
        assertThat(found.getPaymentMethod()).isEqualTo("PIX");
        assertThat(found.getBankAccount().getId()).isEqualTo(bankAccount.getId());

        expenseRepository.delete(found);
        assertThat(expenseRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void findsExpensesByBankAccountId() {
        saveExpense();

        List<Expense> expenses = expenseRepository.findByBankAccountId(bankAccount.getId());

        assertThat(expenses).hasSize(1);
        assertThat(expenses.get(0).getDescription()).isEqualTo("Grocery store");
    }

    @Test
    void findsExpensesByContext() {
        saveExpense();

        UUID userId = bankAccount.getUser().getId();

        assertThat(expenseRepository.findByBankAccount_User_IdAndContext(userId, Context.PERSONAL)).hasSize(1);
        assertThat(expenseRepository.findByBankAccount_User_IdAndContext(userId, Context.COMPANY)).isEmpty();
        assertThat(expenseRepository.findByBankAccount_User_IdAndContext(UUID.randomUUID(), Context.PERSONAL)).isEmpty();
    }

    @Test
    void findsExpensesByDateRange() {
        saveExpense();

        List<Expense> expenses = expenseRepository.findByBankAccount_IdAndDateBetween(
                bankAccount.getId(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

        assertThat(expenses).hasSize(1);
        assertThat(expenses.get(0).getDate()).isEqualTo(LocalDate.of(2026, 1, 15));
        assertThat(expenseRepository.findByBankAccount_IdAndDateBetween(
                UUID.randomUUID(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))).isEmpty();
    }
}
