package com.projeto.backend.services;

import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.FinancialTransactionRequest;
import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.exception.BusinessRuleException;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.Category;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.Expense;
import com.projeto.backend.model.Income;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.CategoryRepository;
import com.projeto.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinancialTransactionManagerTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FinancialTransactionManager transactionManager;

    private UUID userId;
    private User user;
    private BankAccount account;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = new User("12345678901", "Maria Silva", "hash", "maria@example.com", null);
        account = bankAccount(BigDecimal.valueOf(100.0), Context.PERSONAL);
    }

    @Test
    void shouldAddIncomeToBalanceAndFillTransaction() {
        stubAccounts(account);
        stubCategories(Context.PERSONAL, category("Outros", Context.PERSONAL, CategoryType.STANDARD));
        Income income = new Income();

        transactionManager.register(userId, income, new IncomeRequest(
                new BigDecimal("50.25"), DATE, "  Freelance  ", " outros ",
                CategoryType.STANDARD, Context.PERSONAL, account.getId()));

        assertEquals(new BigDecimal("150.25"), account.getCurrentBalance());
        assertEquals(new BigDecimal("50.25"), income.getAmount());
        assertEquals(DATE, income.getDate());
        assertEquals("Freelance", income.getDescription());
        assertEquals("Outros", income.getCategory());
        assertEquals(CategoryType.STANDARD, income.getCategoryType());
        assertEquals(Context.PERSONAL, income.getContext());
        assertSame(account, income.getBankAccount());
    }

    @Test
    void shouldAllowExpenseToMakeBalanceNegative() {
        stubAccounts(account);
        stubCategories(Context.PERSONAL, category("Lazer", Context.PERSONAL, CategoryType.STANDARD));

        transactionManager.register(
                userId, new Expense(), expense("130.50", "Lazer", Context.PERSONAL, account));

        assertEquals(new BigDecimal("-30.50"), account.getCurrentBalance());
    }

    @Test
    void shouldAllowPersonalExpenseFromCompanyAccount() {
        BankAccount companyAccount = bankAccount(BigDecimal.valueOf(1000.0), Context.COMPANY);
        stubAccounts(companyAccount);
        stubCategories(Context.PERSONAL, category("Moradia", Context.PERSONAL, CategoryType.STANDARD));
        Expense expense = new Expense();

        transactionManager.register(
                userId, expense, expense("300.00", "Moradia", Context.PERSONAL, companyAccount));

        assertEquals(new BigDecimal("700.00"), companyAccount.getCurrentBalance());
        assertEquals(Context.PERSONAL, expense.getContext());
    }

    @Test
    void shouldNotAccumulateFloatingPointErrors() {
        account.setCurrentBalance(new BigDecimal("0.10"));
        stubAccounts(account);
        stubCategories(Context.PERSONAL, category("Outros", Context.PERSONAL, CategoryType.STANDARD));

        transactionManager.register(userId, new Income(), income("0.20", "Outros", account));

        assertEquals(new BigDecimal("0.30"), account.getCurrentBalance());
    }

    @Test
    void shouldRejectAccountThatDoesNotBelongToUser() {
        stubAccounts(Set.of(account.getId()));

        assertThrows(
                EntityNotFoundException.class,
                () -> transactionManager.register(userId, new Income(), income("10.00", "Outros", account)));
    }

    @Test
    void shouldRejectUnavailableCategoryWithoutChangingBalance() {
        stubAccounts(account);
        stubCategories(Context.PERSONAL, category("Lazer", Context.PERSONAL, CategoryType.STANDARD));
        Income income = new Income();

        assertThrows(
                BusinessRuleException.class,
                () -> transactionManager.register(userId, income, income("10.00", "Vendas", account)));

        assertEquals(new BigDecimal("100.0"), account.getCurrentBalance());
        assertNull(income.getBankAccount());
    }

    @Test
    void shouldRejectCategoryWithDifferentType() {
        stubAccounts(account);
        stubCategories(Context.PERSONAL, category("Outros", Context.PERSONAL, CategoryType.CUSTOM));

        assertThrows(
                BusinessRuleException.class,
                () -> transactionManager.register(userId, new Income(), income("10.00", "Outros", account)));
    }

    @Test
    void shouldReplacePreviousAmountInTheSameAccount() {
        Expense expense = existingExpense("40.00", account);
        account.setCurrentBalance(new BigDecimal("60.00"));
        stubAccounts(account);
        stubCategories(Context.PERSONAL, category("Lazer", Context.PERSONAL, CategoryType.STANDARD));

        transactionManager.change(userId, expense, expense("25.00", "Lazer", Context.PERSONAL, account));

        assertEquals(new BigDecimal("75.00"), account.getCurrentBalance());
        assertEquals(new BigDecimal("25.00"), expense.getAmount());
    }

    @Test
    void shouldMoveAmountBetweenAccounts() {
        BankAccount newAccount = bankAccount(BigDecimal.valueOf(500.0), Context.PERSONAL);
        Income income = existingIncome("40.00", account);
        account.setCurrentBalance(new BigDecimal("140.00"));
        stubAccounts(account, newAccount);
        stubCategories(Context.PERSONAL, category("Outros", Context.PERSONAL, CategoryType.STANDARD));

        transactionManager.change(userId, income, income("60.00", "Outros", newAccount));

        assertEquals(new BigDecimal("100.00"), account.getCurrentBalance());
        assertEquals(new BigDecimal("560.00"), newAccount.getCurrentBalance());
        assertSame(newAccount, income.getBankAccount());
    }

    @Test
    void shouldKeepTransactionUnchangedWhenNewAccountDoesNotBelongToUser() {
        BankAccount otherUserAccount = bankAccount(BigDecimal.valueOf(500.0), Context.PERSONAL);
        Income income = existingIncome("40.00", account);
        stubAccounts(Set.of(account.getId(), otherUserAccount.getId()), account);

        assertThrows(
                EntityNotFoundException.class,
                () -> transactionManager.change(userId, income, income("60.00", "Outros", otherUserAccount)));

        assertEquals(new BigDecimal("100.0"), account.getCurrentBalance());
        assertEquals(new BigDecimal("500.0"), otherUserAccount.getCurrentBalance());
        assertSame(account, income.getBankAccount());
    }

    @Test
    void shouldKeepTransactionUnchangedWhenNewCategoryIsUnavailable() {
        Income income = existingIncome("40.00", account);
        stubAccounts(account);
        stubCategories(Context.PERSONAL);

        assertThrows(
                BusinessRuleException.class,
                () -> transactionManager.change(userId, income, income("60.00", "Outros", account)));

        assertEquals(new BigDecimal("100.0"), account.getCurrentBalance());
        assertEquals(new BigDecimal("40.00"), income.getAmount());
    }

    @Test
    void shouldRemoveIncomeFromBalance() {
        stubAccounts(account);

        transactionManager.revert(userId, existingIncome("40.00", account));

        assertEquals(new BigDecimal("60.00"), account.getCurrentBalance());
    }

    @Test
    void shouldReturnExpenseToBalance() {
        stubAccounts(account);

        transactionManager.revert(userId, existingExpense("40.00", account));

        assertEquals(new BigDecimal("140.00"), account.getCurrentBalance());
    }

    @Test
    void shouldRequireExistingUser() {
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> transactionManager.requireUser(userId));
    }

    @Test
    void shouldRejectPeriodThatStartsAfterItsEnd() {
        assertThrows(
                BusinessRuleException.class,
                () -> transactionManager.requireValidPeriod(
                        userId, account.getId(), DATE.plusDays(1), DATE));
    }

    @Test
    void shouldAcceptSingleDayPeriod() {
        when(bankAccountRepository.findByIdAndUser_Id(account.getId(), userId))
                .thenReturn(Optional.of(account));

        assertDoesNotThrow(
                () -> transactionManager.requireValidPeriod(userId, account.getId(), DATE, DATE));
    }

    @Test
    void shouldRejectPeriodForAccountOwnedByAnotherUser() {
        when(bankAccountRepository.findByIdAndUser_Id(account.getId(), userId)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> transactionManager.requireValidPeriod(userId, account.getId(), DATE, DATE));
    }

    private void stubAccounts(BankAccount... accounts) {
        Set<UUID> ids = List.of(accounts).stream()
                .map(BankAccount::getId)
                .collect(Collectors.toSet());
        stubAccounts(ids, accounts);
    }

    private void stubAccounts(Set<UUID> ids, BankAccount... found) {
        when(bankAccountRepository.findWithLockByIdInAndUser_IdOrderById(ids, userId))
                .thenReturn(List.of(found));
    }

    private void stubCategories(Context context, Category... categories) {
        when(categoryRepository.findAvailableCategories(context, userId)).thenReturn(List.of(categories));
    }

    private BankAccount bankAccount(BigDecimal balance, Context context) {
        BankAccount bankAccount = new BankAccount("Account", "Bank", balance, context, user);
        ReflectionTestUtils.setField(bankAccount, "id", UUID.randomUUID());
        return bankAccount;
    }

    private Category category(String name, Context context, CategoryType type) {
        return new Category(name, context, type, type == CategoryType.CUSTOM ? user : null);
    }

    private Income existingIncome(String amount, BankAccount bankAccount) {
        Income income = new Income();
        income.setAmount(new BigDecimal(amount));
        income.setBankAccount(bankAccount);
        return income;
    }

    private Expense existingExpense(String amount, BankAccount bankAccount) {
        Expense expense = new Expense();
        expense.setAmount(new BigDecimal(amount));
        expense.setBankAccount(bankAccount);
        return expense;
    }

    private FinancialTransactionRequest income(String amount, String category, BankAccount bankAccount) {
        return new IncomeRequest(
                new BigDecimal(amount), DATE, "Income", category,
                CategoryType.STANDARD, Context.PERSONAL, bankAccount.getId());
    }

    private FinancialTransactionRequest expense(
            String amount, String category, Context context, BankAccount bankAccount) {
        return new ExpenseRequest(
                new BigDecimal(amount), DATE, "Expense", category,
                CategoryType.STANDARD, context, bankAccount.getId(), "PIX");
    }
}
