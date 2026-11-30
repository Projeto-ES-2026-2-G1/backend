package com.projeto.backend.services;

import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.ExpenseResponse;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.Expense;
import com.projeto.backend.repository.ExpenseRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final FinancialTransactionManager transactionManager;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository, FinancialTransactionManager transactionManager) {
        this.expenseRepository = expenseRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    @Transactional
    public ExpenseResponse createExpense(UUID userId, ExpenseRequest request) {
        Expense expense = new Expense();
        transactionManager.register(userId, expense, request);
        expense.setPaymentMethod(request.paymentMethod());
        return toResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional
    public ExpenseResponse updateExpense(UUID userId, UUID expenseId, ExpenseRequest request) {
        Expense expense = findForUpdate(userId, expenseId);
        transactionManager.change(userId, expense, request);
        expense.setPaymentMethod(request.paymentMethod());
        return toResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpenses(UUID userId) {
        transactionManager.requireUser(userId);
        return toResponses(expenseRepository.findByBankAccount_User_IdOrderByDateDescIdDesc(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByContext(UUID userId, Context context) {
        transactionManager.requireUser(userId);
        return toResponses(expenseRepository.findByBankAccount_User_IdAndContextOrderByDateDescIdDesc(userId, context));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByPeriod(
            UUID userId, UUID bankAccountId, LocalDate startDate, LocalDate endDate) {
        transactionManager.requireValidPeriod(userId, bankAccountId, startDate, endDate);
        return toResponses(expenseRepository.findByBankAccount_IdAndDateBetweenOrderByDateDescIdDesc(
            bankAccountId, startDate, endDate));
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpense(UUID userId, UUID expenseId) {
        return toResponse(expenseRepository.findByIdAndBankAccount_User_Id(expenseId, userId)
                .orElseThrow(() -> notFound(expenseId)));
    }

    @Override
    @Transactional
    public void deleteExpense(UUID userId, UUID expenseId) {
        Expense expense = findForUpdate(userId, expenseId);
        transactionManager.revert(userId, expense);
        expenseRepository.delete(expense);
    }

    private Expense findForUpdate(UUID userId, UUID expenseId) {
        return expenseRepository.findWithLockByIdAndBankAccount_User_Id(expenseId, userId)
                .orElseThrow(() -> notFound(expenseId));
    }

    private EntityNotFoundException notFound(UUID expenseId) {
        return new EntityNotFoundException("Expense not found for user: " + expenseId);
    }

    private List<ExpenseResponse> toResponses(List<Expense> expenses) {
        return expenses.stream()
                .map(this::toResponse)
                .toList();
    }

    private ExpenseResponse toResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getAmount(),
                expense.getDate(),
                expense.getDescription(),
                expense.getCategory(),
                expense.getCategoryType(),
                expense.getContext(),
                expense.getBankAccount().getId(),
                expense.getPaymentMethod());
    }
}
