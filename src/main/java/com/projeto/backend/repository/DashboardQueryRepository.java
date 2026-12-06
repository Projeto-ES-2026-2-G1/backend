package com.projeto.backend.repository;

import com.projeto.backend.model.Context;
import com.projeto.backend.model.TransactionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardQueryRepository {

    private static final String TRANSACTIONS = """
            (SELECT 'INCOME' AS type, t.id, t.amount, t.date, t.description, t.category,
                    t.context, t.bank_account_id, a.context AS account_context
             FROM income t JOIN bank_accounts a ON a.id = t.bank_account_id
             WHERE a.user_id = :userId
             UNION ALL
             SELECT 'EXPENSE', t.id, t.amount, t.date, t.description, t.category,
                    t.context, t.bank_account_id, a.context
             FROM expense t JOIN bank_accounts a ON a.id = t.bank_account_id
             WHERE a.user_id = :userId) tx
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public DashboardQueryRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record Totals(BigDecimal income, BigDecimal expense) {
    }

    public record CategoryTotal(TransactionType type, Context context, String category, BigDecimal total) {
    }

    public record MonthlyFlow(YearMonth month, BigDecimal income, BigDecimal expense) {
    }

    public record TransactionRow(
            TransactionType type,
            UUID id,
            LocalDate date,
            String description,
            String category,
            Context context,
            BigDecimal amount,
            UUID bankAccountId) {
    }

    public record Withdrawals(BigDecimal total, long count) {
    }

    public Totals totals(DashboardFilter filter) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String sql = """
                SELECT COALESCE(SUM(tx.amount) FILTER (WHERE tx.type = 'INCOME'), 0) AS income,
                       COALESCE(SUM(tx.amount) FILTER (WHERE tx.type = 'EXPENSE'), 0) AS expense
                FROM """ + TRANSACTIONS + where(filter, true, params);
        return jdbcTemplate.queryForObject(sql, params, (rs, row) -> new Totals(
                rs.getBigDecimal("income"), rs.getBigDecimal("expense")));
    }

    public List<CategoryTotal> categoryTotals(DashboardFilter filter) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String sql = "SELECT tx.type, tx.context, tx.category, SUM(tx.amount) AS total FROM "
                + TRANSACTIONS + where(filter, true, params)
                + " GROUP BY tx.type, tx.context, tx.category ORDER BY total DESC, tx.category";
        return jdbcTemplate.query(sql, params, (rs, row) -> new CategoryTotal(
                TransactionType.valueOf(rs.getString("type")),
                Context.valueOf(rs.getString("context")),
                rs.getString("category"),
                rs.getBigDecimal("total")));
    }

    public List<MonthlyFlow> monthlyFlow(DashboardFilter filter, YearMonth from, YearMonth to) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("flowStart", from.atDay(1))
                .addValue("flowEnd", to.atEndOfMonth());
        String sql = """
                SELECT to_char(date_trunc('month', tx.date), 'YYYY-MM') AS month,
                       COALESCE(SUM(tx.amount) FILTER (WHERE tx.type = 'INCOME'), 0) AS income,
                       COALESCE(SUM(tx.amount) FILTER (WHERE tx.type = 'EXPENSE'), 0) AS expense
                FROM """ + TRANSACTIONS + where(filter, false, params, "tx.date BETWEEN :flowStart AND :flowEnd")
                + " GROUP BY 1 ORDER BY 1";
        return jdbcTemplate.query(sql, params, (rs, row) -> new MonthlyFlow(
                YearMonth.parse(rs.getString("month")),
                rs.getBigDecimal("income"),
                rs.getBigDecimal("expense")));
    }

    public List<TransactionRow> recentTransactions(DashboardFilter filter, int limit) {
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("limit", limit);
        String sql = """
                SELECT tx.type, tx.id, tx.date, tx.description, tx.category, tx.context,
                       tx.amount, tx.bank_account_id
                FROM """ + TRANSACTIONS + where(filter, false, params)
                + " ORDER BY tx.date DESC, tx.id DESC LIMIT :limit";
        return jdbcTemplate.query(sql, params, (rs, row) -> new TransactionRow(
                TransactionType.valueOf(rs.getString("type")),
                rs.getObject("id", UUID.class),
                rs.getObject("date", LocalDate.class),
                rs.getString("description"),
                rs.getString("category"),
                Context.valueOf(rs.getString("context")),
                rs.getBigDecimal("amount"),
                rs.getObject("bank_account_id", UUID.class)));
    }

    public Withdrawals withdrawals(DashboardFilter filter) {
        DashboardFilter scope = new DashboardFilter(
                filter.userId(), filter.startDate(), filter.endDate(), null, null, null, filter.bankAccountId());
        MapSqlParameterSource params = new MapSqlParameterSource();
        String sql = "SELECT COALESCE(SUM(tx.amount), 0) AS total, COUNT(*) AS count FROM "
                + TRANSACTIONS + where(scope, true, params,
                        "tx.type = 'EXPENSE'", "tx.context = 'PERSONAL'", "tx.account_context = 'COMPANY'");
        return jdbcTemplate.queryForObject(sql, params, (rs, row) -> new Withdrawals(
                rs.getBigDecimal("total"), rs.getLong("count")));
    }

    public Map<Context, BigDecimal> balances(DashboardFilter filter) {
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("userId", filter.userId());
        StringBuilder sql = new StringBuilder(
                "SELECT context, SUM(current_balance) AS total FROM bank_accounts WHERE user_id = :userId");
        if (filter.context() != null) {
            sql.append(" AND context = :context");
            params.addValue("context", filter.context().name());
        }
        if (filter.bankAccountId() != null) {
            sql.append(" AND id = :bankAccountId");
            params.addValue("bankAccountId", filter.bankAccountId());
        }
        sql.append(" GROUP BY context");
        Map<Context, BigDecimal> balances = new EnumMap<>(Context.class);
        jdbcTemplate.query(sql.toString(), params, rs -> {
            balances.put(Context.valueOf(rs.getString("context")),
                    BigDecimal.valueOf(rs.getDouble("total")).setScale(2, RoundingMode.HALF_EVEN));
        });
        return balances;
    }

    private static String where(
            DashboardFilter filter, boolean withPeriod, MapSqlParameterSource params, String... extraClauses) {
        params.addValue("userId", filter.userId());
        List<String> clauses = new ArrayList<>(List.of(extraClauses));
        if (withPeriod) {
            clauses.add("tx.date BETWEEN :startDate AND :endDate");
            params.addValue("startDate", filter.startDate());
            params.addValue("endDate", filter.endDate());
        }
        if (filter.context() != null) {
            clauses.add("tx.context = :context");
            params.addValue("context", filter.context().name());
        }
        if (filter.type() != null) {
            clauses.add("tx.type = :type");
            params.addValue("type", filter.type().name());
        }
        if (filter.category() != null) {
            clauses.add("lower(tx.category) = lower(:category)");
            params.addValue("category", filter.category());
        }
        if (filter.bankAccountId() != null) {
            clauses.add("tx.bank_account_id = :bankAccountId");
            params.addValue("bankAccountId", filter.bankAccountId());
        }
        return clauses.isEmpty() ? "" : " WHERE " + String.join(" AND ", clauses);
    }
}
