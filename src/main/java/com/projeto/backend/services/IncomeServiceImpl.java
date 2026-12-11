package com.projeto.backend.services;

import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.dto.IncomeResponse;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.Income;
import com.projeto.backend.repository.IncomeRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class IncomeServiceImpl implements IncomeService {

    private final IncomeRepository incomeRepository;
    private final FinancialTransactionManager transactionManager;

    public IncomeServiceImpl(IncomeRepository incomeRepository, FinancialTransactionManager transactionManager) {
        this.incomeRepository = incomeRepository;
        this.transactionManager = transactionManager;
    }

    @Override
    @Transactional
    public IncomeResponse createIncome(UUID userId, IncomeRequest request) {
        Income income = new Income();
        transactionManager.register(userId, income, request);
        return toResponse(incomeRepository.save(income));
    }

    @Override
    @Transactional
    public IncomeResponse updateIncome(UUID userId, UUID incomeId, IncomeRequest request) {
        Income income = findForUpdate(userId, incomeId);
        transactionManager.change(userId, income, request);
        return toResponse(incomeRepository.save(income));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncomeResponse> getIncomes(UUID userId) {
        transactionManager.requireUser(userId);
        return toResponses(incomeRepository.findByBankAccount_User_IdOrderByDateDescIdDesc(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncomeResponse> getIncomesByContext(UUID userId, Context context) {
        transactionManager.requireUser(userId);
        return toResponses(incomeRepository.findByBankAccount_User_IdAndContextOrderByDateDescIdDesc(userId, context));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncomeResponse> getIncomesByPeriod(
            UUID userId, UUID bankAccountId, LocalDate startDate, LocalDate endDate) {
        transactionManager.requireValidPeriod(userId, bankAccountId, startDate, endDate);
        return toResponses(incomeRepository.findByBankAccount_IdAndDateBetweenOrderByDateDescIdDesc(
            bankAccountId, startDate, endDate));
    }

    @Override
    @Transactional(readOnly = true)
    public IncomeResponse getIncome(UUID userId, UUID incomeId) {
        return toResponse(incomeRepository.findByIdAndBankAccount_User_Id(incomeId, userId)
                .orElseThrow(() -> notFound(incomeId)));
    }

    @Override
    @Transactional
    public void deleteIncome(UUID userId, UUID incomeId) {
        Income income = findForUpdate(userId, incomeId);
        transactionManager.revert(userId, income);
        incomeRepository.delete(income);
    }

    private Income findForUpdate(UUID userId, UUID incomeId) {
        return incomeRepository.findWithLockByIdAndBankAccount_User_Id(incomeId, userId)
                .orElseThrow(() -> notFound(incomeId));
    }

    private EntityNotFoundException notFound(UUID incomeId) {
        return new EntityNotFoundException("Income not found for user: " + incomeId);
    }

    private List<IncomeResponse> toResponses(List<Income> incomes) {
        return incomes.stream()
                .map(this::toResponse)
                .toList();
    }

    private IncomeResponse toResponse(Income income) {
        return new IncomeResponse(
                income.getId(),
                income.getAmount(),
                income.getDate(),
                income.getDescription(),
                income.getCategory(),
                income.getCategoryType(),
                income.getContext(),
                income.getBankAccount().getId());
    }
}
