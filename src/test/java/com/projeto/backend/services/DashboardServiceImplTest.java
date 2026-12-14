package com.projeto.backend.services;

import com.projeto.backend.dto.DashboardQuery;
import com.projeto.backend.dto.DashboardResponse;
import com.projeto.backend.exception.BusinessRuleException;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.TransactionType;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.DashboardFilter;
import com.projeto.backend.repository.DashboardQueryRepository;
import com.projeto.backend.repository.DashboardQueryRepository.CategoryTotal;
import com.projeto.backend.repository.DashboardQueryRepository.MonthlyFlow;
import com.projeto.backend.repository.DashboardQueryRepository.Totals;
import com.projeto.backend.repository.DashboardQueryRepository.TransactionRow;
import com.projeto.backend.repository.DashboardQueryRepository.Withdrawals;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-11-25T15:00:00Z"), DashboardServiceImpl.USER_ZONE);

    @Mock
    private DashboardQueryRepository queries;

    @Mock
    private BankAccountRepository bankAccounts;

    private DashboardServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DashboardServiceImpl(queries, bankAccounts, CLOCK);
        lenient().when(queries.totals(any()))
                .thenReturn(new Totals(new BigDecimal("3500.00"), new BigDecimal("2050.00")));
        lenient().when(queries.withdrawals(any())).thenReturn(new Withdrawals(new BigDecimal("400.00"), 1));
        lenient().when(queries.balances(any())).thenReturn(Map.of(Context.COMPANY, new BigDecimal("1000.00")));
        lenient().when(queries.categoryTotals(any())).thenReturn(List.of());
        lenient().when(queries.monthlyFlow(any(), any(), any())).thenReturn(List.of());
        lenient().when(queries.recentTransactions(any(), anyInt())).thenReturn(List.of());
    }

    @Test
    void shouldDefaultToCurrentMonthInUserTimeZone() {
        DashboardResponse response = service.getDashboard(USER_ID, emptyQuery());

        assertThat(response.period().startDate()).isEqualTo(LocalDate.of(2026, 11, 1));
        assertThat(response.period().endDate()).isEqualTo(LocalDate.of(2026, 11, 30));
    }

    @Test
    void shouldUseCurrentMonthOfSaoPauloAtMonthBoundary() {
        Clock lateOnLastDay = Clock.fixed(Instant.parse("2026-12-01T01:00:00Z"), DashboardServiceImpl.USER_ZONE);
        DashboardServiceImpl boundaryService = new DashboardServiceImpl(queries, bankAccounts, lateOnLastDay);

        DashboardResponse response = boundaryService.getDashboard(USER_ID, emptyQuery());

        assertThat(response.period().startDate()).isEqualTo(LocalDate.of(2026, 11, 1));
    }

    @Test
    void shouldPassNormalizedFilterToQueries() {
        UUID accountId = UUID.randomUUID();
        when(bankAccounts.findByIdAndUser_Id(accountId, USER_ID)).thenReturn(Optional.of(mock(BankAccount.class)));
        DashboardQuery query = new DashboardQuery(
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                Context.COMPANY, TransactionType.EXPENSE, "  Aluguel  ", accountId);

        service.getDashboard(USER_ID, query);

        ArgumentCaptor<DashboardFilter> filter = ArgumentCaptor.forClass(DashboardFilter.class);
        verify(queries).totals(filter.capture());
        assertThat(filter.getValue()).isEqualTo(new DashboardFilter(
                USER_ID, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                Context.COMPANY, TransactionType.EXPENSE, "Aluguel", accountId));
        verify(queries).recentTransactions(filter.getValue(), DashboardServiceImpl.RECENT_TRANSACTIONS_LIMIT);
        verify(queries).monthlyFlow(filter.getValue(), YearMonth.of(2026, 5), YearMonth.of(2026, 10));
    }

    @Test
    void shouldIgnoreBlankCategory() {
        service.getDashboard(USER_ID, new DashboardQuery(null, null, null, null, "   ", null));

        ArgumentCaptor<DashboardFilter> filter = ArgumentCaptor.forClass(DashboardFilter.class);
        verify(queries).totals(filter.capture());
        assertThat(filter.getValue().category()).isNull();
    }

    @Test
    void shouldComputeResultAndBalancesWithZeroForMissingContext() {
        DashboardResponse response = service.getDashboard(USER_ID, emptyQuery());

        assertThat(response.summary().income()).isEqualByComparingTo("3500.00");
        assertThat(response.summary().expense()).isEqualByComparingTo("2050.00");
        assertThat(response.summary().result()).isEqualByComparingTo("1450.00");
        assertThat(response.balances().company()).isEqualByComparingTo("1000.00");
        assertThat(response.balances().personal()).isEqualByComparingTo("0");
        assertThat(response.balances().total()).isEqualByComparingTo("1000.00");
        assertThat(response.withdrawals().total()).isEqualByComparingTo("400.00");
        assertThat(response.withdrawals().count()).isEqualTo(1);
    }

    @Test
    void shouldFillCashFlowWithSixConsecutiveMonthsEndingAtEndDate() {
        when(queries.monthlyFlow(any(), eq(YearMonth.of(2026, 6)), eq(YearMonth.of(2026, 11)))).thenReturn(List.of(
                new MonthlyFlow(YearMonth.of(2026, 9), new BigDecimal("700.00"), BigDecimal.ZERO),
                new MonthlyFlow(YearMonth.of(2026, 11), new BigDecimal("3500.00"), new BigDecimal("2050.00"))));

        List<DashboardResponse.MonthlyFlow> cashFlow = service.getDashboard(USER_ID, emptyQuery()).cashFlow();

        assertThat(cashFlow).extracting(DashboardResponse.MonthlyFlow::month).containsExactly(
                YearMonth.of(2026, 6), YearMonth.of(2026, 7), YearMonth.of(2026, 8),
                YearMonth.of(2026, 9), YearMonth.of(2026, 10), YearMonth.of(2026, 11));
        assertThat(cashFlow.get(0).income()).isEqualByComparingTo("0");
        assertThat(cashFlow.get(3).income()).isEqualByComparingTo("700.00");
        assertThat(cashFlow.get(5).expense()).isEqualByComparingTo("2050.00");
    }

    @Test
    void shouldMapCategoriesAndRecentTransactions() {
        UUID transactionId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        when(queries.categoryTotals(any())).thenReturn(List.of(
                new CategoryTotal(TransactionType.EXPENSE, Context.COMPANY, "Aluguel", new BigDecimal("1200.00"))));
        when(queries.recentTransactions(any(), anyInt())).thenReturn(List.of(new TransactionRow(
                TransactionType.INCOME, transactionId, LocalDate.of(2026, 11, 20), "Freelance", "Freelance",
                Context.PERSONAL, new BigDecimal("500.00"), accountId)));

        DashboardResponse response = service.getDashboard(USER_ID, emptyQuery());

        assertThat(response.categories()).containsExactly(new DashboardResponse.CategoryTotal(
                TransactionType.EXPENSE, Context.COMPANY, "Aluguel", new BigDecimal("1200.00")));
        assertThat(response.recentTransactions()).containsExactly(new DashboardResponse.RecentTransaction(
                transactionId, TransactionType.INCOME, LocalDate.of(2026, 11, 20), "Freelance", "Freelance",
                Context.PERSONAL, new BigDecimal("500.00"), accountId));
    }

    @Test
    void shouldRejectStartDateAfterEndDate() {
        DashboardQuery query = new DashboardQuery(
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1), null, null, null, null);

        assertThrows(BusinessRuleException.class, () -> service.getDashboard(USER_ID, query));
        verifyNoInteractions(queries);
    }

    @Test
    void shouldRejectBankAccountOfAnotherUser() {
        UUID accountId = UUID.randomUUID();
        when(bankAccounts.findByIdAndUser_Id(accountId, USER_ID)).thenReturn(Optional.empty());
        DashboardQuery query = new DashboardQuery(null, null, null, null, null, accountId);

        assertThrows(EntityNotFoundException.class, () -> service.getDashboard(USER_ID, query));
        verifyNoInteractions(queries);
    }

    private static DashboardQuery emptyQuery() {
        return new DashboardQuery(null, null, null, null, null, null);
    }
}
