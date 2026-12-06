package com.projeto.backend.services;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.dto.BankAccountCreateRequest;
import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.ExpenseResponse;
import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.dto.IncomeResponse;
import com.projeto.backend.exception.BusinessRuleException;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.Category;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.CategoryRepository;
import com.projeto.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FinancialTransactionServiceIntegrationTest extends AbstractIntegrationTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    @Autowired
    private IncomeService incomeService;

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private BankAccountService bankAccountService;

    @Autowired
    private UserRepository users;

    @Autowired
    private BankAccountRepository bankAccounts;

    @Autowired
    private CategoryRepository categories;

    private User user;
    private BankAccount personalAccount;
    private BankAccount companyAccount;

    @BeforeEach
    void setUp() {
        user = createUser();
        personalAccount = createAccount(user, BigDecimal.valueOf(100.0), Context.PERSONAL);
        companyAccount = createAccount(user, BigDecimal.valueOf(1000.0), Context.COMPANY);
    }

    @Test
    void shouldKeepBalanceInSyncThroughoutIncomeLifecycle() {
        IncomeResponse created = incomeService.createIncome(user.getId(), income("50.25", personalAccount));
        assertNotNull(created.id());
        assertEquals(new BigDecimal("150.25"), balanceOf(personalAccount));

        IncomeResponse updated = incomeService.updateIncome(
                user.getId(), created.id(), income("80.00", personalAccount));
        assertEquals(created.id(), updated.id());
        assertEquals(new BigDecimal("180.00"), balanceOf(personalAccount));

        incomeService.updateIncome(user.getId(), created.id(), income("80.00", companyAccount));
        assertEquals(new BigDecimal("100.00"), balanceOf(personalAccount));
        assertEquals(new BigDecimal("1080.00"), balanceOf(companyAccount));
        assertEquals(companyAccount.getId(), incomeService.getIncome(user.getId(), created.id()).bankAccountId());

        incomeService.deleteIncome(user.getId(), created.id());
        assertEquals(new BigDecimal("1000.00"), balanceOf(companyAccount));
        assertThrows(
                EntityNotFoundException.class,
                () -> incomeService.getIncome(user.getId(), created.id()));
    }

    @Test
    void shouldKeepBalanceInSyncThroughoutExpenseLifecycle() {
        ExpenseResponse created = expenseService.createExpense(user.getId(), expense("130.50", personalAccount));
        assertEquals("PIX", created.paymentMethod());
        assertEquals(new BigDecimal("-30.50"), balanceOf(personalAccount));

        expenseService.updateExpense(user.getId(), created.id(), expense("30.00", personalAccount));
        assertEquals(new BigDecimal("70.00"), balanceOf(personalAccount));

        expenseService.updateExpense(user.getId(), created.id(), expense("30.00", companyAccount));
        assertEquals(new BigDecimal("100.00"), balanceOf(personalAccount));
        assertEquals(new BigDecimal("970.00"), balanceOf(companyAccount));

        expenseService.deleteExpense(user.getId(), created.id());
        assertEquals(new BigDecimal("1000.00"), balanceOf(companyAccount));
        assertThrows(
                EntityNotFoundException.class,
                () -> expenseService.getExpense(user.getId(), created.id()));
    }

    @Test
    void shouldRegisterPersonalWithdrawalFromCompanyAccount() {
        ExpenseResponse withdrawal =
                expenseService.createExpense(user.getId(), expense("200.00", companyAccount));

        assertEquals(Context.PERSONAL, withdrawal.context());
        assertEquals(new BigDecimal("800.00"), balanceOf(companyAccount));
        assertEquals(1, expenseService.getExpensesByContext(user.getId(), Context.PERSONAL).size());
        assertTrue(expenseService.getExpensesByContext(user.getId(), Context.COMPANY).isEmpty());
    }

    @Test
    void shouldAcceptOnlyCustomCategoriesOwnedByUser() {
        categories.saveAndFlush(new Category("Freelance", Context.PERSONAL, CategoryType.CUSTOM, user));
        IncomeRequest request = income("10.00", "Freelance", CategoryType.CUSTOM, personalAccount);

        assertEquals("Freelance", incomeService.createIncome(user.getId(), request).category());

        User otherUser = createUser();
        BankAccount otherAccount = createAccount(otherUser, BigDecimal.ZERO, Context.PERSONAL);
        assertThrows(
                BusinessRuleException.class,
                () -> incomeService.createIncome(
                        otherUser.getId(),
                        income("10.00", "Freelance", CategoryType.CUSTOM, otherAccount)));
        assertEquals(BigDecimal.ZERO, balanceOf(otherAccount));
    }

    @Test
    void shouldRejectCategoryFromAnotherContext() {
        assertThrows(
                BusinessRuleException.class,
                () -> incomeService.createIncome(
                        user.getId(), income("10.00", "Vendas", CategoryType.STANDARD, personalAccount)));

        assertEquals(new BigDecimal("100.0"), balanceOf(personalAccount));
    }

    @Test
    void shouldIsolateTransactionsBetweenUsers() {
        IncomeResponse income = incomeService.createIncome(user.getId(), income("10.00", personalAccount));
        ExpenseResponse expense = expenseService.createExpense(user.getId(), expense("10.00", personalAccount));
        UUID otherUserId = createUser().getId();

        assertThrows(EntityNotFoundException.class, () -> incomeService.getIncome(otherUserId, income.id()));
        assertThrows(EntityNotFoundException.class, () -> incomeService.deleteIncome(otherUserId, income.id()));
        assertThrows(
                EntityNotFoundException.class,
                () -> incomeService.updateIncome(otherUserId, income.id(), income("1.00", personalAccount)));
        assertThrows(
                EntityNotFoundException.class,
                () -> incomeService.createIncome(otherUserId, income("1.00", personalAccount)));
        assertThrows(EntityNotFoundException.class, () -> expenseService.getExpense(otherUserId, expense.id()));
        assertThrows(
                EntityNotFoundException.class,
                () -> expenseService.deleteExpense(otherUserId, expense.id()));
        assertThrows(
                EntityNotFoundException.class,
                () -> expenseService.getExpensesByPeriod(otherUserId, personalAccount.getId(), DATE, DATE));
        assertTrue(incomeService.getIncomes(otherUserId).isEmpty());
        assertTrue(expenseService.getExpenses(otherUserId).isEmpty());
        assertEquals(new BigDecimal("100.00"), balanceOf(personalAccount));
    }

    @Test
    void shouldValidateRequestsInsideServices() {
        assertThrows(
                ConstraintViolationException.class,
                () -> incomeService.createIncome(user.getId(), income("-1.00", personalAccount)));
        assertThrows(
                ConstraintViolationException.class,
                () -> expenseService.createExpense(user.getId(), expense("0.00", personalAccount)));

        IncomeResponse income = incomeService.createIncome(user.getId(), income("10.00", personalAccount));
        ExpenseResponse expense = expenseService.createExpense(user.getId(), expense("10.00", personalAccount));
        assertThrows(
                ConstraintViolationException.class,
                () -> incomeService.updateIncome(user.getId(), income.id(), income("1.001", personalAccount)));
        assertThrows(
                ConstraintViolationException.class,
                () -> expenseService.updateExpense(
                        user.getId(), expense.id(), expense("100000000.00", personalAccount)));
        assertEquals(new BigDecimal("100.00"), balanceOf(personalAccount));
    }

    @Test
    void shouldFilterTransactionsByPeriod() {
        incomeService.createIncome(user.getId(), income("10.00", personalAccount));
        expenseService.createExpense(user.getId(), expense("10.00", personalAccount));
        UUID accountId = personalAccount.getId();

        assertEquals(1, incomeService.getIncomesByPeriod(user.getId(), accountId, DATE, DATE).size());
        assertEquals(1, expenseService.getExpensesByPeriod(user.getId(), accountId, DATE, DATE).size());
        assertTrue(incomeService.getIncomesByPeriod(
                user.getId(), accountId, DATE.plusDays(1), DATE.plusDays(2)).isEmpty());
        assertThrows(
                BusinessRuleException.class,
                () -> incomeService.getIncomesByPeriod(user.getId(), accountId, DATE, DATE.minusDays(1)));
    }

    @Test
    void shouldKeepTransactionsWhenInitialBalanceChanges() {
        expenseService.createExpense(user.getId(), expense("30.00", personalAccount));

        bankAccountService.updateBankAccount(
                user.getId(),
                personalAccount.getId(),
                new BankAccountCreateRequest("Account", "Bank", BigDecimal.valueOf(500.0), Context.PERSONAL));

        assertEquals(new BigDecimal("470.00"), balanceOf(personalAccount));
    }

    @Test
    void shouldNotLoseConcurrentBalanceChanges() throws Exception {
        runConcurrently(() -> incomeService.createIncome(user.getId(), income("10.00", personalAccount)));

        assertEquals(new BigDecimal("200.00"), balanceOf(personalAccount));
        assertEquals(10, incomeService.getIncomes(user.getId()).size());
    }

    @Test
    void shouldNotLoseConcurrentUpdatesOfTheSameTransaction() throws Exception {
        ExpenseResponse expense = expenseService.createExpense(user.getId(), expense("10.00", personalAccount));

        runConcurrently(() -> expenseService.updateExpense(
                user.getId(),
                expense.id(),
                expense(ThreadLocalRandom.current().nextInt(1, 90) + ".00", personalAccount)));

        BigDecimal amount = expenseService.getExpense(user.getId(), expense.id()).amount();
        assertEquals(new BigDecimal("100.00").subtract(amount), balanceOf(personalAccount));
    }

    private void runConcurrently(Runnable action) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(5);
        try {
            List<Future<?>> results = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                results.add(executor.submit(action));
            }
            for (Future<?> result : results) {
                result.get(30, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private User createUser() {
        String document = String.format("%011d", ThreadLocalRandom.current().nextLong(100_000_000_000L));
        return users.saveAndFlush(new User(
                document, "Maria Silva", "hash", UUID.randomUUID() + "@example.com", null));
    }

    private BankAccount createAccount(User owner, BigDecimal balance, Context context) {
        return bankAccounts.saveAndFlush(new BankAccount("Account", "Bank", balance, context, owner));
    }

    private BigDecimal balanceOf(BankAccount bankAccount) {
        return bankAccounts.findById(bankAccount.getId()).orElseThrow().getCurrentBalance();
    }

    private IncomeRequest income(String amount, BankAccount bankAccount) {
        return income(amount, "Outros", CategoryType.STANDARD, bankAccount);
    }

    private IncomeRequest income(
            String amount, String category, CategoryType categoryType, BankAccount bankAccount) {
        return new IncomeRequest(
                new BigDecimal(amount), DATE, "Income", category,
                categoryType, Context.PERSONAL, bankAccount.getId());
    }

    private ExpenseRequest expense(String amount, BankAccount bankAccount) {
        return new ExpenseRequest(
                new BigDecimal(amount), DATE, "Expense", "Outros",
                CategoryType.STANDARD, Context.PERSONAL, bankAccount.getId(), "PIX");
    }
}
