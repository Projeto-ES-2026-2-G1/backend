package com.projeto.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.dto.IncomeResponse;
import com.projeto.backend.exception.ApiExceptionHandler;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.services.IncomeService;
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

@WebMvcTest(IncomeController.class)
@Import(ApiExceptionHandler.class)
class IncomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IncomeService incomeService;

    @Test
    void shouldCreateIncome() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        IncomeRequest request = new IncomeRequest(
                new BigDecimal("500.00"), LocalDate.of(2026, 10, 10), "Venda", "Venda",
                CategoryType.STANDARD, Context.COMPANY, accountId
        );

        IncomeResponse response = new IncomeResponse(
                UUID.randomUUID(), new BigDecimal("500.00"), LocalDate.of(2026, 10, 10),
                "Venda", "Venda", CategoryType.STANDARD, Context.COMPANY, accountId
        );

        when(incomeService.createIncome(eq(userId), any())).thenReturn(response);

        mockMvc.perform(post("/api/users/{userId}/incomes", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(500.00));
    }

    @Test
    void shouldGetIncomes() throws Exception {
        UUID userId = UUID.randomUUID();
        when(incomeService.getIncomes(userId)).thenReturn(List.of());

        mockMvc.perform(get("/api/users/{userId}/incomes", userId))
                .andExpect(status().isOk());

        verify(incomeService).getIncomes(userId);
    }

    @Test
    void shouldGetIncome() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID incomeId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        IncomeResponse response = new IncomeResponse(
                incomeId, new BigDecimal("500.00"), LocalDate.of(2026, 10, 10),
                "Venda", "Venda", CategoryType.STANDARD, Context.COMPANY, accountId
        );

        when(incomeService.getIncome(userId, incomeId)).thenReturn(response);

        mockMvc.perform(get("/api/users/{userId}/incomes/{incomeId}", userId, incomeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(incomeId.toString()))
                .andExpect(jsonPath("$.amount").value(500.00));

        verify(incomeService).getIncome(userId, incomeId);
    }

    @Test
    void shouldUpdateIncome() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID incomeId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        IncomeRequest request = new IncomeRequest(
                new BigDecimal("600.00"), LocalDate.of(2026, 10, 10), "Venda Atualizada",
                "Venda", CategoryType.STANDARD, Context.COMPANY, accountId
        );

        IncomeResponse response = new IncomeResponse(
                incomeId, new BigDecimal("600.00"), LocalDate.of(2026, 10, 10),
                "Venda Atualizada", "Venda", CategoryType.STANDARD, Context.COMPANY, accountId
        );

        when(incomeService.updateIncome(eq(userId), eq(incomeId), any())).thenReturn(response);

        mockMvc.perform(put("/api/users/{userId}/incomes/{incomeId}", userId, incomeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(600.00))
                .andExpect(jsonPath("$.description").value("Venda Atualizada"));

        verify(incomeService).updateIncome(eq(userId), eq(incomeId), any());
    }

    @Test
    void shouldDeleteIncome() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID incomeId = UUID.randomUUID();

        mockMvc.perform(delete("/api/users/{userId}/incomes/{incomeId}", userId, incomeId))
                .andExpect(status().isNoContent());

        verify(incomeService).deleteIncome(userId, incomeId);
    }
}