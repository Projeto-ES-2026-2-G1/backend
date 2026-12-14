package com.projeto.backend.controller;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.security.DpopTestSupport;
import com.projeto.backend.services.AccessTokenService;
import com.projeto.backend.services.ExpenseService;
import com.projeto.backend.services.IncomeService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DashboardControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String NOVEMBER = "?startDate=2026-11-01&endDate=2026-11-30";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private BankAccountRepository bankAccounts;

    @Autowired
    private IncomeService incomeService;

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private AccessTokenService accessTokenService;

    private final DpopTestSupport device = new DpopTestSupport();
    private User user;
    private User otherUser;
    private BankAccount companyAccount;
    private BankAccount personalAccount;

    @BeforeEach
    void setUp() {
        user = createUser();
        otherUser = createUser();
        companyAccount = bankAccounts.saveAndFlush(new BankAccount(
                "Conta PJ", "Banco", BigDecimal.valueOf(1000.0), Context.COMPANY, user));
        personalAccount = bankAccounts.saveAndFlush(new BankAccount(
                "Conta PF", "Banco", BigDecimal.valueOf(200.0), Context.PERSONAL, user));

        income("3000.00", "2026-11-05", "Vendas", Context.COMPANY, companyAccount);
        income("500.00", "2026-11-20", "Outros", Context.PERSONAL, personalAccount);
        expense("1200.00", "2026-11-10", "Aluguel", Context.COMPANY, companyAccount);
        expense("150.00", "2026-11-15", "Alimentação", Context.PERSONAL, personalAccount);
        expense("400.00", "2026-11-18", "Lazer", Context.PERSONAL, companyAccount);
    }

    @AfterEach
    void cleanUp() {
        users.deleteAllById(List.of(user.getId(), otherUser.getId()));
    }

    @Test
    void shouldReturnConsolidatedMetricsForPeriod() throws Exception {
        mockMvc.perform(get(dashboardUrl(user) + NOVEMBER).with(authenticatedAs(user)))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.period.startDate").value("2026-11-01"))
                .andExpect(jsonPath("$.period.endDate").value("2026-11-30"))
                .andExpect(jsonPath("$.balances.company").value(2400.0))
                .andExpect(jsonPath("$.balances.personal").value(550.0))
                .andExpect(jsonPath("$.balances.total").value(2950.0))
                .andExpect(jsonPath("$.summary.income").value(3500.0))
                .andExpect(jsonPath("$.summary.expense").value(1750.0))
                .andExpect(jsonPath("$.summary.result").value(1750.0))
                .andExpect(jsonPath("$.withdrawals.total").value(400.0))
                .andExpect(jsonPath("$.withdrawals.count").value(1))
                .andExpect(jsonPath("$.categories[0].category").value("Vendas"))
                .andExpect(jsonPath("$.categories[0].type").value("INCOME"))
                .andExpect(jsonPath("$.categories[0].context").value("COMPANY"))
                .andExpect(jsonPath("$.categories.length()").value(5))
                .andExpect(jsonPath("$.cashFlow.length()").value(6))
                .andExpect(jsonPath("$.cashFlow[0].month").value("2026-06"))
                .andExpect(jsonPath("$.cashFlow[5].month").value("2026-11"))
                .andExpect(jsonPath("$.cashFlow[5].income").value(3500.0))
                .andExpect(jsonPath("$.cashFlow[5].expense").value(1750.0))
                .andExpect(jsonPath("$.recentTransactions.length()").value(5))
                .andExpect(jsonPath("$.recentTransactions[0].date").value("2026-11-20"))
                .andExpect(jsonPath("$.recentTransactions[0].type").value("INCOME"))
                .andExpect(jsonPath("$.recentTransactions[0].bankAccountId").value(personalAccount.getId().toString()));
    }

    @Test
    void shouldApplyContextFilterToFlowsAndBalances() throws Exception {
        mockMvc.perform(get(dashboardUrl(user) + NOVEMBER + "&context=COMPANY").with(authenticatedAs(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.income").value(3000.0))
                .andExpect(jsonPath("$.summary.expense").value(1200.0))
                .andExpect(jsonPath("$.balances.company").value(2400.0))
                .andExpect(jsonPath("$.balances.personal").value(0))
                .andExpect(jsonPath("$.withdrawals.total").value(400.0));
    }

    @Test
    void shouldDefaultToCurrentMonth() throws Exception {
        YearMonth currentMonth = YearMonth.now(ZoneId.of("America/Sao_Paulo"));

        mockMvc.perform(get(dashboardUrl(user)).with(authenticatedAs(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period.startDate").value(currentMonth.atDay(1).toString()))
                .andExpect(jsonPath("$.period.endDate").value(currentMonth.atEndOfMonth().toString()));
    }

    @Test
    void shouldRejectStartDateAfterEndDate() throws Exception {
        mockMvc.perform(get(dashboardUrl(user) + "?startDate=2026-11-30&endDate=2026-11-01")
                        .with(authenticatedAs(user)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("Start date must not be after end date"));
    }

    @Test
    void shouldRejectBankAccountOfAnotherUser() throws Exception {
        BankAccount otherAccount = bankAccounts.saveAndFlush(
                new BankAccount("Outra", "Banco", BigDecimal.valueOf(10.0), Context.COMPANY, otherUser));

        mockMvc.perform(get(dashboardUrl(user) + "?bankAccountId=" + otherAccount.getId())
                        .with(authenticatedAs(user)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidParameterFormat() throws Exception {
        mockMvc.perform(get(dashboardUrl(user) + "?context=EVERYTHING").with(authenticatedAs(user)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(dashboardUrl(user) + "?startDate=01/11/2026").with(authenticatedAs(user)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRequireAuthenticationAndOwnership() throws Exception {
        mockMvc.perform(get(dashboardUrl(user)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get(dashboardUrl(otherUser)).with(authenticatedAs(user)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));
    }

    private String dashboardUrl(User owner) {
        return "/api/users/" + owner.getId() + "/dashboard";
    }

    private RequestPostProcessor authenticatedAs(User owner) {
        return device.authorization(accessTokenService.issueToken(owner.getId(), device.binding()).token());
    }

    private User createUser() {
        return users.saveAndFlush(new User(
                String.format("%011d", ThreadLocalRandom.current().nextLong(100_000_000_000L)),
                "Usuário do Dashboard",
                "hash",
                UUID.randomUUID() + "@example.com",
                null));
    }

    private void income(String amount, String date, String category, Context context, BankAccount account) {
        incomeService.createIncome(user.getId(), new IncomeRequest(
                new BigDecimal(amount), LocalDate.parse(date), category, category,
                CategoryType.STANDARD, context, account.getId()));
    }

    private void expense(String amount, String date, String category, Context context, BankAccount account) {
        expenseService.createExpense(user.getId(), new ExpenseRequest(
                new BigDecimal(amount), LocalDate.parse(date), category, category,
                CategoryType.STANDARD, context, account.getId(), null));
    }
}
