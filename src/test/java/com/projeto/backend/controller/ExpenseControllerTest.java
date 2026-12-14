package com.projeto.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.ExpenseResponse;
import com.projeto.backend.exception.ApiExceptionHandler;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.services.ExpenseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExpenseController.class)
@Import(ApiExceptionHandler.class)
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ExpenseService expenseService;

    @Test
    void shouldCreateExpense() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        ExpenseRequest request = new ExpenseRequest(
                new BigDecimal("150.00"), LocalDate.of(2026, 10, 11), "Conta de Luz", "Energia",
                CategoryType.STANDARD, Context.COMPANY, accountId, "PIX"
        );

        ExpenseResponse response = new ExpenseResponse(
                UUID.randomUUID(), new BigDecimal("150.00"), LocalDate.of(2026, 10, 11),
                "Conta de Luz", "Energia", CategoryType.STANDARD, Context.COMPANY, accountId, "PIX"
        );

        when(expenseService.createExpense(eq(userId), any())).thenReturn(response);

        mockMvc.perform(post("/api/users/{userId}/expenses", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(150.00))
                .andExpect(jsonPath("$.paymentMethod").value("PIX"));
    }

    @Test
    void shouldGetExpenses() throws Exception {
        UUID userId = UUID.randomUUID();
        when(expenseService.getExpenses(userId)).thenReturn(List.of());

        mockMvc.perform(get("/api/users/{userId}/expenses", userId))
                .andExpect(status().isOk());

        verify(expenseService).getExpenses(userId);
    }

    @Test
    void shouldGetExpense() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID expenseId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        ExpenseResponse response = new ExpenseResponse(
                expenseId, new BigDecimal("150.00"), LocalDate.of(2026, 10, 11),
                "Conta de Luz", "Energia", CategoryType.STANDARD, Context.COMPANY, accountId, "PIX"
        );

        when(expenseService.getExpense(userId, expenseId)).thenReturn(response);

        mockMvc.perform(get("/api/users/{userId}/expenses/{expenseId}", userId, expenseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expenseId.toString()))
                .andExpect(jsonPath("$.amount").value(150.00));

        verify(expenseService).getExpense(userId, expenseId);
    }

    @Test
    void shouldUpdateExpense() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID expenseId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        ExpenseRequest request = new ExpenseRequest(
                new BigDecimal("200.00"), LocalDate.of(2026, 10, 11), "Conta de Luz Atualizada",
                "Energia", CategoryType.STANDARD, Context.COMPANY, accountId, "PIX"
        );

        ExpenseResponse response = new ExpenseResponse(
                expenseId, new BigDecimal("200.00"), LocalDate.of(2026, 10, 11),
                "Conta de Luz Atualizada", "Energia", CategoryType.STANDARD, Context.COMPANY, accountId, "PIX"
        );

        when(expenseService.updateExpense(eq(userId), eq(expenseId), any())).thenReturn(response);

        mockMvc.perform(put("/api/users/{userId}/expenses/{expenseId}", userId, expenseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(200.00))
                .andExpect(jsonPath("$.description").value("Conta de Luz Atualizada"));

        verify(expenseService).updateExpense(eq(userId), eq(expenseId), any());
    }

    @Test
    void shouldDeleteExpense() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID expenseId = UUID.randomUUID();

        mockMvc.perform(delete("/api/users/{userId}/expenses/{expenseId}", userId, expenseId))
                .andExpect(status().isNoContent());

        verify(expenseService).deleteExpense(userId, expenseId);
    }
}