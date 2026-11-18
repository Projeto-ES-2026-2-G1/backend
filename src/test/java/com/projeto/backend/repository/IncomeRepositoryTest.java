package com.projeto.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.time.LocalDate;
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
        User user = userRepository.saveAndFlush(new User("12345678901", "Mary Smith", "hash", "mary@example.com", null));
        BankAccount bankAccount = bankAccountRepository.saveAndFlush(
                new BankAccount("Checking account", "Example Bank", 1000.0, Context.PERSONAL, user));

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
        assertThat(incomeRepository.findByBankAccount_User_IdAndContext(bankAccount.getUser().getId(), Context.COMPANY)).hasSize(1);
        assertThat(incomeRepository.findByBankAccount_IdAndDateBetween(
                bankAccount.getId(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))).hasSize(1);

        incomeRepository.delete(saved);
        assertThat(incomeRepository.findById(saved.getId())).isEmpty();
    }
}
