package com.projeto.backend.dto;

import com.projeto.backend.model.Context;
import com.projeto.backend.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DtoImmutabilityTest {

    @Test
    void shouldDefensivelyCopyDashboardResponseLists() {
        List<DashboardResponse.CategoryTotal> categories = new ArrayList<>();
        categories.add(new DashboardResponse.CategoryTotal(
                TransactionType.INCOME, Context.COMPANY, "Vendas", new BigDecimal("100.00")));
        List<DashboardResponse.MonthlyFlow> cashFlow = new ArrayList<>();
        cashFlow.add(new DashboardResponse.MonthlyFlow(
                YearMonth.of(2026, 10), new BigDecimal("100.00"), BigDecimal.ZERO));
        List<DashboardResponse.RecentTransaction> recent = new ArrayList<>();
        recent.add(new DashboardResponse.RecentTransaction(
                UUID.randomUUID(), TransactionType.INCOME, LocalDate.of(2026, 10, 10),
                "Venda", "Vendas", Context.COMPANY, new BigDecimal("100.00"), UUID.randomUUID()));

        DashboardResponse response = new DashboardResponse(
                null, null, null, null, categories, cashFlow, recent);
        categories.clear();
        cashFlow.clear();
        recent.clear();

        assertEquals(1, response.categories().size());
        assertEquals(1, response.cashFlow().size());
        assertEquals(1, response.recentTransactions().size());
        assertThrows(UnsupportedOperationException.class, () -> response.categories().clear());
        assertThrows(UnsupportedOperationException.class, () -> response.cashFlow().clear());
        assertThrows(UnsupportedOperationException.class, () -> response.recentTransactions().clear());
    }

    @Test
    void shouldPreserveNullListsInDashboardResponse() {
        DashboardResponse response = new DashboardResponse(null, null, null, null, null, null, null);

        assertNull(response.categories());
        assertNull(response.cashFlow());
        assertNull(response.recentTransactions());
    }

    @Test
    void shouldDefensivelyCopyCsvImportConfirmRequestLists() {
        List<IncomeRequest> incomes = new ArrayList<>();
        List<ExpenseRequest> expenses = new ArrayList<>();

        CsvImportConfirmRequest request = new CsvImportConfirmRequest(incomes, expenses);
        incomes.add(null);
        expenses.add(null);

        assertTrue(request.incomes().isEmpty());
        assertTrue(request.expenses().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> request.incomes().clear());
        assertThrows(UnsupportedOperationException.class, () -> request.expenses().clear());
    }

    @Test
    void shouldPreserveNullListsInCsvImportConfirmRequest() {
        CsvImportConfirmRequest request = new CsvImportConfirmRequest(null, null);

        assertNull(request.incomes());
        assertNull(request.expenses());
    }

    @Test
    void shouldDefensivelyCopyCsvTransactionPreviewResponseList() {
        List<CsvTransactionPreviewItem> items = new ArrayList<>();

        CsvTransactionPreviewResponse response = new CsvTransactionPreviewResponse("extrato.csv", 1, 1, items);
        items.add(null);

        assertTrue(response.previewItems().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> response.previewItems().clear());
    }

    @Test
    void shouldPreserveNullListInCsvTransactionPreviewResponse() {
        CsvTransactionPreviewResponse response = new CsvTransactionPreviewResponse("extrato.csv", 0, 0, null);

        assertNull(response.previewItems());
    }
}
