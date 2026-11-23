package com.projeto.backend.services;

import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.dto.IncomeResponse;
import com.projeto.backend.exception.BusinessRuleException;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.Income;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.IncomeRepository;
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
class IncomeServiceImplTest {

    private static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    @Mock
    private IncomeRepository incomeRepository;

    @Mock
    private FinancialTransactionManager transactionManager;

    @InjectMocks
    private IncomeServiceImpl incomeService;

    private UUID userId;
    private BankAccount account;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        User user = new User("12345678901", "Maria Silva", "hash", "maria@example.com", null);
        account = new BankAccount("Account", "Bank", 100.0, Context.PERSONAL, user);
        ReflectionTestUtils.setField(account, "id", UUID.randomUUID());
    }

    @Test
    void shouldRegisterAndSaveIncome() {
        IncomeRequest request = request();
        doAnswer(invocation -> {
            copy(request, invocation.getArgument(1));
            return null;
        }).when(transactionManager).register(eq(userId), any(Income.class), eq(request));
        when(incomeRepository.save(any(Income.class))).thenAnswer(invocation -> invocation.getArgument(0));

        IncomeResponse response = incomeService.createIncome(userId, request);

        assertEquals(request.amount(), response.amount());
        assertEquals(request.date(), response.date());
        assertEquals(request.description(), response.description());
        assertEquals(request.category(), response.category());
        assertEquals(request.categoryType(), response.categoryType());
        assertEquals(request.context(), response.context());
        assertEquals(account.getId(), response.bankAccountId());
    }

    @Test
    void shouldNotSaveIncomeWhenBusinessRuleFails() {
        IncomeRequest request = request();
        doThrow(new BusinessRuleException("Category is not available"))
                .when(transactionManager).register(eq(userId), any(Income.class), eq(request));

        assertThrows(BusinessRuleException.class, () -> incomeService.createIncome(userId, request));

        verify(incomeRepository, never()).save(any());
    }

    @Test
    void shouldChangeAndSaveIncome() {
        Income income = income(1L, DATE);
        IncomeRequest request = request();
        when(incomeRepository.findWithLockByIdAndBankAccount_User_Id(1L, userId)).thenReturn(Optional.of(income));
        when(incomeRepository.save(income)).thenReturn(income);

        IncomeResponse response = incomeService.updateIncome(userId, 1L, request);

        verify(transactionManager).change(userId, income, request);
        assertEquals(1L, response.id());
    }

    @Test
    void shouldNotUpdateIncomeOwnedByAnotherUser() {
        when(incomeRepository.findWithLockByIdAndBankAccount_User_Id(1L, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> incomeService.updateIncome(userId, 1L, request()));

        verifyNoInteractions(transactionManager);
    }

    @Test
    void shouldListIncomesFromMostRecentToOldest() {
        when(incomeRepository.findByBankAccount_User_Id(userId)).thenReturn(List.of(
                income(1L, DATE), income(2L, DATE.plusDays(1)), income(3L, DATE)));

        List<IncomeResponse> responses = incomeService.getIncomes(userId);

        verify(transactionManager).requireUser(userId);
        assertEquals(List.of(2L, 3L, 1L), responses.stream().map(IncomeResponse::id).toList());
    }

    @Test
    void shouldListIncomesByContext() {
        when(incomeRepository.findByBankAccount_User_IdAndContext(userId, Context.PERSONAL))
                .thenReturn(List.of(income(1L, DATE)));

        List<IncomeResponse> responses = incomeService.getIncomesByContext(userId, Context.PERSONAL);

        verify(transactionManager).requireUser(userId);
        assertEquals(1, responses.size());
    }

    @Test
    void shouldNotListIncomesForMissingUser() {
        doThrow(new EntityNotFoundException("User not found")).when(transactionManager).requireUser(userId);

        assertThrows(EntityNotFoundException.class, () -> incomeService.getIncomes(userId));
        assertThrows(
                EntityNotFoundException.class,
                () -> incomeService.getIncomesByContext(userId, Context.PERSONAL));

        verifyNoInteractions(incomeRepository);
    }

    @Test
    void shouldListIncomesByPeriod() {
        LocalDate endDate = DATE.plusDays(10);
        when(incomeRepository.findByBankAccount_IdAndDateBetween(account.getId(), DATE, endDate))
                .thenReturn(List.of(income(1L, DATE)));

        List<IncomeResponse> responses =
                incomeService.getIncomesByPeriod(userId, account.getId(), DATE, endDate);

        verify(transactionManager).requireValidPeriod(userId, account.getId(), DATE, endDate);
        assertEquals(1, responses.size());
    }

    @Test
    void shouldNotListIncomesForInvalidPeriod() {
        LocalDate endDate = DATE.minusDays(1);
        doThrow(new BusinessRuleException("Start date must not be after end date"))
                .when(transactionManager).requireValidPeriod(userId, account.getId(), DATE, endDate);

        assertThrows(
                BusinessRuleException.class,
                () -> incomeService.getIncomesByPeriod(userId, account.getId(), DATE, endDate));

        verifyNoInteractions(incomeRepository);
    }

    @Test
    void shouldFindIncomeOwnedByUser() {
        when(incomeRepository.findByIdAndBankAccount_User_Id(1L, userId))
                .thenReturn(Optional.of(income(1L, DATE)));

        assertEquals(1L, incomeService.getIncome(userId, 1L).id());
    }

    @Test
    void shouldNotFindIncomeOwnedByAnotherUser() {
        when(incomeRepository.findByIdAndBankAccount_User_Id(1L, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> incomeService.getIncome(userId, 1L));
    }

    @Test
    void shouldRevertBalanceBeforeDeletingIncome() {
        Income income = income(1L, DATE);
        when(incomeRepository.findWithLockByIdAndBankAccount_User_Id(1L, userId)).thenReturn(Optional.of(income));

        incomeService.deleteIncome(userId, 1L);

        InOrder order = inOrder(transactionManager, incomeRepository);
        order.verify(transactionManager).revert(userId, income);
        order.verify(incomeRepository).delete(income);
    }

    @Test
    void shouldNotDeleteIncomeOwnedByAnotherUser() {
        when(incomeRepository.findWithLockByIdAndBankAccount_User_Id(1L, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> incomeService.deleteIncome(userId, 1L));

        verify(incomeRepository, never()).delete(any());
        verifyNoInteractions(transactionManager);
    }

    private IncomeRequest request() {
        return new IncomeRequest(
                new BigDecimal("150.00"), DATE, "Description", "Outros",
                CategoryType.STANDARD, Context.PERSONAL, account.getId());
    }

    private void copy(IncomeRequest request, Income income) {
        income.setAmount(request.amount());
        income.setDate(request.date());
        income.setDescription(request.description());
        income.setCategory(request.category());
        income.setCategoryType(request.categoryType());
        income.setContext(request.context());
        income.setBankAccount(account);
    }

    private Income income(Long id, LocalDate date) {
        Income income = new Income();
        copy(request(), income);
        income.setId(id);
        income.setDate(date);
        return income;
    }
}
