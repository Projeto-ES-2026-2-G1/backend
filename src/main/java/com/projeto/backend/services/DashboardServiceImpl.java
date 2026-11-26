package com.projeto.backend.services;

import com.projeto.backend.dto.DashboardQuery;
import com.projeto.backend.dto.DashboardResponse;
import com.projeto.backend.exception.BusinessRuleException;
import com.projeto.backend.model.Context;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.DashboardFilter;
import com.projeto.backend.repository.DashboardQueryRepository;
import com.projeto.backend.repository.DashboardQueryRepository.MonthlyFlow;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardServiceImpl implements DashboardService {

    static final int CASH_FLOW_MONTHS = 6;
    static final int RECENT_TRANSACTIONS_LIMIT = 10;
    static final ZoneId USER_ZONE = ZoneId.of("America/Sao_Paulo");

    private final DashboardQueryRepository dashboardQueryRepository;
    private final BankAccountRepository bankAccountRepository;
    private final Clock clock;

    @Autowired
    public DashboardServiceImpl(
            DashboardQueryRepository dashboardQueryRepository,
            BankAccountRepository bankAccountRepository) {
        this(dashboardQueryRepository, bankAccountRepository, Clock.system(USER_ZONE));
    }

    DashboardServiceImpl(
            DashboardQueryRepository dashboardQueryRepository,
            BankAccountRepository bankAccountRepository,
            Clock clock) {
        this.dashboardQueryRepository = dashboardQueryRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(UUID userId, DashboardQuery query) {
        DashboardFilter filter = toFilter(userId, query);

        DashboardQueryRepository.Totals totals = dashboardQueryRepository.totals(filter);
        DashboardQueryRepository.Withdrawals withdrawals = dashboardQueryRepository.withdrawals(filter);
        YearMonth lastMonth = YearMonth.from(filter.endDate());

        return new DashboardResponse(
                new DashboardResponse.Period(filter.startDate(), filter.endDate()),
                toBalances(dashboardQueryRepository.balances(filter)),
                new DashboardResponse.Summary(
                        totals.income(), totals.expense(), totals.income().subtract(totals.expense())),
                new DashboardResponse.Withdrawals(withdrawals.total(), withdrawals.count()),
                dashboardQueryRepository.categoryTotals(filter).stream()
                        .map(total -> new DashboardResponse.CategoryTotal(
                                total.type(), total.context(), total.category(), total.total()))
                        .toList(),
                toCashFlow(dashboardQueryRepository.monthlyFlow(
                        filter, lastMonth.minusMonths(CASH_FLOW_MONTHS - 1), lastMonth), lastMonth),
                dashboardQueryRepository.recentTransactions(filter, RECENT_TRANSACTIONS_LIMIT).stream()
                        .map(row -> new DashboardResponse.RecentTransaction(
                                row.id(), row.type(), row.date(), row.description(), row.category(),
                                row.context(), row.amount(), row.bankAccountId()))
                        .toList());
    }

    private DashboardFilter toFilter(UUID userId, DashboardQuery query) {
        YearMonth currentMonth = YearMonth.now(clock);
        LocalDate startDate = query.startDate() != null ? query.startDate() : currentMonth.atDay(1);
        LocalDate endDate = query.endDate() != null ? query.endDate() : currentMonth.atEndOfMonth();
        if (startDate.isAfter(endDate)) {
            throw new BusinessRuleException("Start date must not be after end date");
        }
        if (query.bankAccountId() != null
                && bankAccountRepository.findByIdAndUser_Id(query.bankAccountId(), userId).isEmpty()) {
            throw new EntityNotFoundException("Bank account not found for user: " + query.bankAccountId());
        }
        String category = query.category() == null || query.category().isBlank() ? null : query.category().trim();
        return new DashboardFilter(
                userId, startDate, endDate, query.context(), query.type(), category, query.bankAccountId());
    }

    private static DashboardResponse.Balances toBalances(Map<Context, BigDecimal> balances) {
        BigDecimal company = balances.getOrDefault(Context.COMPANY, BigDecimal.ZERO);
        BigDecimal personal = balances.getOrDefault(Context.PERSONAL, BigDecimal.ZERO);
        return new DashboardResponse.Balances(company, personal, company.add(personal));
    }

    private static List<DashboardResponse.MonthlyFlow> toCashFlow(List<MonthlyFlow> flows, YearMonth lastMonth) {
        Map<YearMonth, MonthlyFlow> byMonth = flows.stream()
                .collect(Collectors.toMap(MonthlyFlow::month, Function.identity()));
        List<DashboardResponse.MonthlyFlow> cashFlow = new ArrayList<>(CASH_FLOW_MONTHS);
        for (YearMonth month = lastMonth.minusMonths(CASH_FLOW_MONTHS - 1);
                !month.isAfter(lastMonth);
                month = month.plusMonths(1)) {
            MonthlyFlow flow = byMonth.get(month);
            cashFlow.add(flow == null
                    ? new DashboardResponse.MonthlyFlow(month, BigDecimal.ZERO, BigDecimal.ZERO)
                    : new DashboardResponse.MonthlyFlow(month, flow.income(), flow.expense()));
        }
        return cashFlow;
    }
}
