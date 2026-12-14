package com.projeto.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.Income;
import com.projeto.backend.model.User;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class IncomeRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private IncomeRepository incomeRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesFindsAndFiltersIncome() {
        User user = userRepository.saveAndFlush(
                new User("12345678901", "Mary Smith", "hash", "mary@example.com", null));
        BankAccount bankAccount = bankAccountRepository.saveAndFlush(
                new BankAccount(
                        "Checking account", "Example Bank", BigDecimal.valueOf(1000.0), Context.PERSONAL, user));

        Income income = new Income();
        income.setAmount(new BigDecimal("500.00"));
        income.setDate(LocalDate.of(2026, 1, 10));
        income.setDescription("Freelance");
        income.setCategory("Freelance");
        income.setCategoryType(CategoryType.STANDARD);
        income.setContext(Context.COMPANY);
        income.setBankAccount(bankAccount);

        Income saved = incomeRepository.saveAndFlush(income);

        assertThat(saved.getId()).isNotNull();
        assertThat(incomeRepository.findByBankAccountId(bankAccount.getId())).hasSize(1);
        assertThat(incomeRepository.findByBankAccount_User_IdAndContextOrderByDateDescIdDesc(
            bankAccount.getUser().getId(), Context.COMPANY)).hasSize(1);
        assertThat(incomeRepository.findByBankAccount_IdAndDateBetweenOrderByDateDescIdDesc(
                bankAccount.getId(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))).hasSize(1);

        incomeRepository.delete(saved);
        assertThat(incomeRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void returnsIncomesByUserContextAndPeriodInDescendingDateOrder() {
        User user = userRepository.saveAndFlush(
                new User("12345678901", "Mary Smith", "hash", "mary@example.com", null));
        BankAccount bankAccount = bankAccountRepository.saveAndFlush(
                new BankAccount(
                        "Checking account", "Example Bank", BigDecimal.valueOf(1000.0), Context.PERSONAL, user));
        Income oldest = saveIncome(bankAccount, LocalDate.of(2026, 1, 10));
        Income newest = saveIncome(bankAccount, LocalDate.of(2026, 1, 12));
        Income middle = saveIncome(bankAccount, LocalDate.of(2026, 1, 11));

        assertOrdered(
                incomeRepository.findByBankAccount_User_IdOrderByDateDescIdDesc(user.getId()),
                newest, middle, oldest);
        assertOrdered(incomeRepository.findByBankAccount_User_IdAndContextOrderByDateDescIdDesc(
                user.getId(), Context.COMPANY), newest, middle, oldest);
        assertOrdered(incomeRepository.findByBankAccount_IdAndDateBetweenOrderByDateDescIdDesc(
                bankAccount.getId(), LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 12)), newest, middle, oldest);
    }

    private Income saveIncome(BankAccount bankAccount, LocalDate date) {
        Income income = new Income();
        income.setAmount(new BigDecimal("10.00"));
        income.setDate(date);
        income.setDescription("Freelance");
        income.setCategory("Freelance");
        income.setCategoryType(CategoryType.STANDARD);
        income.setContext(Context.COMPANY);
        income.setBankAccount(bankAccount);
        return incomeRepository.saveAndFlush(income);
    }

    private void assertOrdered(List<Income> incomes, Income... expected) {
        assertThat(incomes).extracting(Income::getId)
                .containsExactlyElementsOf(java.util.Arrays.stream(expected).map(Income::getId).toList());
    }
}
