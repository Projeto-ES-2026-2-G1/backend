package com.projeto.backend.repository;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.Expense;
import com.projeto.backend.model.FinancialTransaction;
import com.projeto.backend.model.Income;
import com.projeto.backend.model.TransactionType;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.DashboardQueryRepository.CategoryTotal;
import com.projeto.backend.repository.DashboardQueryRepository.MonthlyFlow;
import com.projeto.backend.repository.DashboardQueryRepository.TransactionRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(DashboardQueryRepository.class)
class DashboardQueryRepositoryIntegrationTest extends AbstractIntegrationTest {

    private static final LocalDate START = LocalDate.of(2026, 11, 1);
    private static final LocalDate END = LocalDate.of(2026, 11, 30);

    @Autowired
    private DashboardQueryRepository dashboard;

    @Autowired
    private UserRepository users;

    @Autowired
    private BankAccountRepository bankAccounts;

    @Autowired
    private IncomeRepository incomes;

    @Autowired
    private ExpenseRepository expenses;

    private User user;
    private BankAccount companyAccount;
    private BankAccount personalAccount;

    @BeforeEach
    void setUp() {
        user = users.saveAndFlush(new User("32345678901", "Maria Silva", "hash", "dashboard@example.com", null));
        companyAccount = bankAccounts.saveAndFlush(
                new BankAccount("Conta PJ", "Banco", BigDecimal.valueOf(1000.0), Context.COMPANY, user));
        personalAccount = bankAccounts.saveAndFlush(
                new BankAccount("Conta PF", "Banco", BigDecimal.valueOf(200.0), Context.PERSONAL, user));

        income("3000.00", "2026-11-05", "Vendas", Context.COMPANY, companyAccount);
        income("500.00", "2026-11-20", "Freelance", Context.PERSONAL, personalAccount);
        expense("1200.00", "2026-11-10", "Aluguel", Context.COMPANY, companyAccount);
        expense("300.00", "2026-11-12", "Fornecedores", Context.COMPANY, companyAccount);
        expense("150.00", "2026-11-15", "Alimentação", Context.PERSONAL, personalAccount);
        expense("400.00", "2026-11-18", "Lazer", Context.PERSONAL, companyAccount);
        expense("999.00", "2026-10-28", "Aluguel", Context.COMPANY, companyAccount);
        income("700.00", "2026-09-03", "Vendas", Context.COMPANY, companyAccount);

        User otherUser = users.saveAndFlush(new User("42345678901", "Outro", "hash", "outro@example.com", null));
        BankAccount otherAccount = bankAccounts.saveAndFlush(
                new BankAccount("Outra", "Banco", BigDecimal.valueOf(50.0), Context.COMPANY, otherUser));
        income("9999.00", "2026-11-05", "Vendas", Context.COMPANY, otherAccount);
        expense("9999.00", "2026-11-05", "Lazer", Context.PERSONAL, otherAccount);
    }

    @Test
    void shouldSumIncomeAndExpenseOfUserWithinPeriod() {
        DashboardQueryRepository.Totals totals = dashboard.totals(filter());

        assertThat(totals.income()).isEqualByComparingTo("3500.00");
        assertThat(totals.expense()).isEqualByComparingTo("2050.00");
    }

    @Test
    void shouldApplyContextTypeCategoryAndAccountFilters() {
        assertThat(dashboard.totals(filter(Context.COMPANY, null, null, null)).expense())
                .isEqualByComparingTo("1500.00");
        assertThat(dashboard.totals(filter(null, TransactionType.INCOME, null, null)).expense())
                .isEqualByComparingTo("0");
        assertThat(dashboard.totals(filter(null, null, "aluguel", null)).expense())
                .isEqualByComparingTo("1200.00");
        assertThat(dashboard.totals(filter(null, null, null, personalAccount.getId())).income())
                .isEqualByComparingTo("500.00");
    }

    @Test
    void shouldReturnZerosWhenThereAreNoTransactions() {
        DashboardFilter emptyPeriod = new DashboardFilter(
                user.getId(), LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 31), null, null, null, null);

        assertThat(dashboard.totals(emptyPeriod).income()).isEqualByComparingTo("0");
        assertThat(dashboard.categoryTotals(emptyPeriod)).isEmpty();
        assertThat(dashboard.withdrawals(emptyPeriod).count()).isZero();
    }

    @Test
    void shouldGroupTotalsByTypeContextAndCategoryLargestFirst() {
        List<CategoryTotal> totals = dashboard.categoryTotals(filter(null, TransactionType.EXPENSE, null, null));

        assertThat(totals).extracting(CategoryTotal::category)
                .containsExactly("Aluguel", "Lazer", "Fornecedores", "Alimentação");
        assertThat(totals.get(0).context()).isEqualTo(Context.COMPANY);
        assertThat(totals.get(0).total()).isEqualByComparingTo("1200.00");
    }

    @Test
    void shouldGroupFlowByMonthIgnoringPeriodFilter() {
        List<MonthlyFlow> flow = dashboard.monthlyFlow(filter(), YearMonth.of(2026, 6), YearMonth.of(2026, 11));

        assertThat(flow).extracting(MonthlyFlow::month)
                .containsExactly(YearMonth.of(2026, 9), YearMonth.of(2026, 10), YearMonth.of(2026, 11));
        assertThat(flow.get(0).income()).isEqualByComparingTo("700.00");
        assertThat(flow.get(1).expense()).isEqualByComparingTo("999.00");
        assertThat(flow.get(2).income()).isEqualByComparingTo("3500.00");
        assertThat(flow.get(2).expense()).isEqualByComparingTo("2050.00");
    }

    @Test
    void shouldListMostRecentTransactionsFirstRespectingLimit() {
        List<TransactionRow> recent = dashboard.recentTransactions(filter(), 3);

        assertThat(recent).extracting(TransactionRow::date).containsExactly(
                LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 18), LocalDate.of(2026, 11, 15));
        assertThat(recent.get(0).type()).isEqualTo(TransactionType.INCOME);
        assertThat(recent.get(1).bankAccountId()).isEqualTo(companyAccount.getId());
    }

    @Test
    void shouldCountPersonalExpensesPaidWithCompanyAccountsAsWithdrawals() {
        DashboardQueryRepository.Withdrawals withdrawals = dashboard.withdrawals(
                filter(Context.COMPANY, null, null, null));

        assertThat(withdrawals.total()).isEqualByComparingTo("400.00");
        assertThat(withdrawals.count()).isEqualTo(1);
    }

    @Test
    void shouldSumCurrentBalancesByAccountContext() {
        Map<Context, BigDecimal> balances = dashboard.balances(filter());

        assertThat(balances.get(Context.COMPANY)).isEqualByComparingTo("1000.00");
        assertThat(balances.get(Context.PERSONAL)).isEqualByComparingTo("200.00");
        assertThat(dashboard.balances(filter(Context.PERSONAL, null, null, null))).containsOnlyKeys(Context.PERSONAL);
        assertThat(dashboard.balances(filter(null, null, null, companyAccount.getId())))
                .containsOnlyKeys(Context.COMPANY);
    }

    private DashboardFilter filter() {
        return filter(null, null, null, null);
    }

    private DashboardFilter filter(Context context, TransactionType type, String category, UUID bankAccountId) {
        return new DashboardFilter(user.getId(), START, END, context, type, category, bankAccountId);
    }

    private void income(String amount, String date, String category, Context context, BankAccount account) {
        incomes.saveAndFlush(fill(new Income(), amount, date, category, context, account));
    }

    private void expense(String amount, String date, String category, Context context, BankAccount account) {
        expenses.saveAndFlush(fill(new Expense(), amount, date, category, context, account));
    }

    private static <T extends FinancialTransaction> T fill(
            T transaction, String amount, String date, String category, Context context, BankAccount account) {
        transaction.setAmount(new BigDecimal(amount));
        transaction.setDate(LocalDate.parse(date));
        transaction.setDescription(category);
        transaction.setCategory(category);
        transaction.setCategoryType(CategoryType.STANDARD);
        transaction.setContext(context);
        transaction.setBankAccount(account);
        return transaction;
    }
}
