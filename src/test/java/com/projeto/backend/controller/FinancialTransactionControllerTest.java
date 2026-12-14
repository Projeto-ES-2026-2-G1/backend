package com.projeto.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.backend.dto.CsvImportConfirmRequest;
import com.projeto.backend.dto.CsvTransactionPreviewResponse;
import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.exception.ApiExceptionHandler;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.services.CsvImportService;
import com.projeto.backend.services.ExpenseService;
import com.projeto.backend.services.IncomeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FinancialTransactionController.class)
@Import(ApiExceptionHandler.class)
class FinancialTransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IncomeService incomeService;

    @MockitoBean
    private ExpenseService expenseService;

    @MockitoBean
    private CsvImportService csvImportService;

    @Test
    void shouldReturnCsvPreviewOnUpload() throws Exception {
        UUID userId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "extrato.csv", MediaType.TEXT_PLAIN_VALUE, "csv data".getBytes(StandardCharsets.UTF_8));

        CsvTransactionPreviewResponse fakeResponse = new CsvTransactionPreviewResponse(
                "extrato.csv", 10, 8, Collections.emptyList());
        when(csvImportService.parseCsvFile(any())).thenReturn(fakeResponse);

        mockMvc.perform(multipart("/api/users/{userId}/transactions/import/preview", userId)
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalFileName").value("extrato.csv"))
                .andExpect(jsonPath("$.totalRows").value(10))
                .andExpect(jsonPath("$.validRows").value(8));

        verify(csvImportService).parseCsvFile(any());
    }

    @Test
    void shouldProcessConfirmedTransactions() throws Exception {
        UUID userId = UUID.randomUUID();

        IncomeRequest income = new IncomeRequest(
                new BigDecimal("1000.00"),
                LocalDate.of(2026, 10, 10),
                "Salário",
                "Salário",
                CategoryType.STANDARD,
                Context.PERSONAL,
                UUID.randomUUID()
        );
        CsvImportConfirmRequest requestObj = new CsvImportConfirmRequest(List.of(income), List.of());
        String jsonPayload = objectMapper.writeValueAsString(requestObj);

        mockMvc.perform(post("/api/users/{userId}/transactions/import/confirm", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isCreated());

        verify(incomeService, times(1)).createIncome(eq(userId), any(IncomeRequest.class));
        verify(expenseService, times(0)).createExpense(any(), any());
    }

    @Test
    void shouldProcessConfirmedTransactionsWithEmptyLists() throws Exception {
        UUID userId = UUID.randomUUID();
        CsvImportConfirmRequest requestObj = new CsvImportConfirmRequest(List.of(), List.of());
        String jsonPayload = objectMapper.writeValueAsString(requestObj);

        mockMvc.perform(post("/api/users/{userId}/transactions/import/confirm", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isCreated());

        verify(incomeService, times(0)).createIncome(any(), any());
        verify(expenseService, times(0)).createExpense(any(), any());
    }

    @Test
    void shouldProcessConfirmedTransactionsWithOnlyExpenses() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        ExpenseRequest expense = new ExpenseRequest(
                new BigDecimal("50.00"),
                LocalDate.of(2026, 10, 10),
                "Internet",
                "Serviços",
                CategoryType.STANDARD,
                Context.PERSONAL,
                accountId,
                "Boleto"
        );
        CsvImportConfirmRequest requestObj = new CsvImportConfirmRequest(List.of(), List.of(expense));
        String jsonPayload = objectMapper.writeValueAsString(requestObj);

        mockMvc.perform(post("/api/users/{userId}/transactions/import/confirm", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isCreated());

        verify(incomeService, times(0)).createIncome(any(), any());
        verify(expenseService, times(1)).createExpense(eq(userId), any(ExpenseRequest.class));
    }
}