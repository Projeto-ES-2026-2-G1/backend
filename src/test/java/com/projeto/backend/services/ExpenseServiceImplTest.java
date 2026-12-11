package com.projeto.backend.services;

import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.ExpenseResponse;
import com.projeto.backend.exception.BusinessRuleException;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.Expense;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.ExpenseRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceImplTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);
    private static final UUID ID = new UUID(0, 1);
    private static final UUID SECOND_ID = new UUID(0, 2);
    private static final UUID THIRD_ID = new UUID(0, 3);

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private FinancialTransactionManager transactionManager;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    private UUID userId;
    private BankAccount account;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        User user = new User("12345678901", "Maria Silva", "hash", "maria@example.com", null);
        account = new BankAccount("Account", "Bank", BigDecimal.valueOf(100.0), Context.PERSONAL, user);
        ReflectionTestUtils.setField(account, "id", UUID.randomUUID());
    }

    @Test
    void shouldRegisterAndSaveExpense() {
        ExpenseRequest request = request();
        doAnswer(invocation -> {
            copy(request, invocation.getArgument(1));
            return null;
        }).when(transactionManager).register(eq(userId), any(Expense.class), eq(request));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ExpenseResponse response = expenseService.createExpense(userId, request);

        assertEquals(request.amount(), response.amount());
        assertEquals(request.date(), response.date());
        assertEquals(request.description(), response.description());
        assertEquals(request.category(), response.category());
        assertEquals(request.categoryType(), response.categoryType());
        assertEquals(request.context(), response.context());
        assertEquals(account.getId(), response.bankAccountId());
        assertEquals("PIX", response.paymentMethod());
    }

    @Test
    void shouldNotSaveExpenseWhenBusinessRuleFails() {
        ExpenseRequest request = request();
        doThrow(new BusinessRuleException("Category is not available"))
                .when(transactionManager).register(eq(userId), any(Expense.class), eq(request));

        assertThrows(BusinessRuleException.class, () -> expenseService.createExpense(userId, request));

        verify(expenseRepository, never()).save(any());
    }

    @Test
    void shouldChangeAndSaveExpense() {
        Expense expense = expense(ID, DATE);
        ExpenseRequest request = request();
        when(expenseRepository.findWithLockByIdAndBankAccount_User_Id(ID, userId)).thenReturn(Optional.of(expense));
        when(expenseRepository.save(expense)).thenReturn(expense);

        ExpenseResponse response = expenseService.updateExpense(userId, ID, request);

        verify(transactionManager).change(userId, expense, request);
        assertEquals(ID, response.id());
        assertEquals("PIX", response.paymentMethod());
    }

    @Test
    void shouldNotUpdateExpenseOwnedByAnotherUser() {
        when(expenseRepository.findWithLockByIdAndBankAccount_User_Id(ID, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> expenseService.updateExpense(userId, ID, request()));

        verifyNoInteractions(transactionManager);
    }

    @Test
    void shouldListExpensesFromMostRecentToOldest() {
        when(expenseRepository.findByBankAccount_User_IdOrderByDateDescIdDesc(userId)).thenReturn(List.of(
            expense(SECOND_ID, DATE.plusDays(1)), expense(THIRD_ID, DATE), expense(ID, DATE)));

        List<ExpenseResponse> responses = expenseService.getExpenses(userId);

        verify(transactionManager).requireUser(userId);
        assertEquals(List.of(SECOND_ID, THIRD_ID, ID), responses.stream().map(ExpenseResponse::id).toList());
    }

    @Test
    void shouldListExpensesByContext() {
        when(expenseRepository.findByBankAccount_User_IdAndContextOrderByDateDescIdDesc(userId, Context.PERSONAL))
                .thenReturn(List.of(expense(ID, DATE)));

        List<ExpenseResponse> responses = expenseService.getExpensesByContext(userId, Context.PERSONAL);

        verify(transactionManager).requireUser(userId);
        assertEquals(1, responses.size());
    }

    @Test
    void shouldNotListExpensesForMissingUser() {
        doThrow(new EntityNotFoundException("User not found")).when(transactionManager).requireUser(userId);

        assertThrows(EntityNotFoundException.class, () -> expenseService.getExpenses(userId));
        assertThrows(
                EntityNotFoundException.class,
                () -> expenseService.getExpensesByContext(userId, Context.PERSONAL));

        verifyNoInteractions(expenseRepository);
    }

    @Test
    void shouldListExpensesByPeriod() {
        LocalDate endDate = DATE.plusDays(10);
        when(expenseRepository.findByBankAccount_IdAndDateBetweenOrderByDateDescIdDesc(account.getId(), DATE, endDate))
                .thenReturn(List.of(expense(ID, DATE)));

        List<ExpenseResponse> responses =
                expenseService.getExpensesByPeriod(userId, account.getId(), DATE, endDate);

        verify(transactionManager).requireValidPeriod(userId, account.getId(), DATE, endDate);
        assertEquals(1, responses.size());
    }

    @Test
    void shouldNotListExpensesForInvalidPeriod() {
        LocalDate endDate = DATE.minusDays(1);
        doThrow(new BusinessRuleException("Start date must not be after end date"))
                .when(transactionManager).requireValidPeriod(userId, account.getId(), DATE, endDate);

        assertThrows(
                BusinessRuleException.class,
                () -> expenseService.getExpensesByPeriod(userId, account.getId(), DATE, endDate));

        verifyNoInteractions(expenseRepository);
    }

    @Test
    void shouldFindExpenseOwnedByUser() {
        when(expenseRepository.findByIdAndBankAccount_User_Id(ID, userId))
                .thenReturn(Optional.of(expense(ID, DATE)));

        assertEquals(ID, expenseService.getExpense(userId, ID).id());
    }

    @Test
    void shouldNotFindExpenseOwnedByAnotherUser() {
        when(expenseRepository.findByIdAndBankAccount_User_Id(ID, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> expenseService.getExpense(userId, ID));
    }

    @Test
    void shouldRevertBalanceBeforeDeletingExpense() {
        Expense expense = expense(ID, DATE);
        when(expenseRepository.findWithLockByIdAndBankAccount_User_Id(ID, userId)).thenReturn(Optional.of(expense));

        expenseService.deleteExpense(userId, ID);

        InOrder order = inOrder(transactionManager, expenseRepository);
        order.verify(transactionManager).revert(userId, expense);
        order.verify(expenseRepository).delete(expense);
    }

    @Test
    void shouldNotDeleteExpenseOwnedByAnotherUser() {
        when(expenseRepository.findWithLockByIdAndBankAccount_User_Id(ID, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> expenseService.deleteExpense(userId, ID));

        verify(expenseRepository, never()).delete(any());
        verifyNoInteractions(transactionManager);
    }

    private ExpenseRequest request() {
        return new ExpenseRequest(
                new BigDecimal("150.00"), DATE, "Description", "Outros",
                CategoryType.STANDARD, Context.PERSONAL, account.getId(), "PIX");
    }

    private void copy(ExpenseRequest request, Expense expense) {
        expense.setAmount(request.amount());
        expense.setDate(request.date());
        expense.setDescription(request.description());
        expense.setCategory(request.category());
        expense.setCategoryType(request.categoryType());
        expense.setContext(request.context());
        expense.setBankAccount(account);
    }

    private Expense expense(UUID id, LocalDate date) {
        Expense expense = new Expense();
        copy(request(), expense);
        expense.setId(id);
        expense.setDate(date);
        expense.setPaymentMethod("CASH");
        return expense;
    }
}
