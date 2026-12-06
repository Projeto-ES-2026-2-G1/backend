package com.projeto.backend.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.projeto.backend.dto.BankAccountCreateRequest;
import com.projeto.backend.dto.BankAccountResponse;
import com.projeto.backend.exception.ApiExceptionHandler;
import com.projeto.backend.model.Context;
import com.projeto.backend.services.BankAccountService;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BankAccountController.class)
@Import(ApiExceptionHandler.class)
class BankAccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BankAccountService bankAccountService;

    @Test
    void shouldCreateBankAccountForUser() throws Exception {
        UUID userId = UUID.randomUUID();
        BankAccountResponse response = response(userId);
        when(bankAccountService.createBankAccount(userId, request()))
                .thenReturn(response);

        mockMvc.perform(post("/api/users/{userId}/bank-accounts", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Main account",
                                  "financialInstitution": "Bank",
                                  "initialBalance": 125.5,
                                  "context": "PERSONAL"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.id().toString()))
                .andExpect(jsonPath("$.name").value("Main account"))
                .andExpect(jsonPath("$.initialBalance").value(125.5))
                .andExpect(jsonPath("$.context").value("PERSONAL"))
                .andExpect(jsonPath("$.userId").value(userId.toString()));

        verify(bankAccountService).createBankAccount(userId, request());
    }

    @Test
    void shouldRejectInvalidCreateRequest() throws Exception {
        UUID userId = UUID.randomUUID();

        mockMvc.perform(post("/api/users/{userId}/bank-accounts", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " ",
                                  "financialInstitution": "Bank",
                                  "initialBalance": 125.5,
                                  "context": "PERSONAL"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("name: must not be blank"));

        verifyNoInteractions(bankAccountService);
    }

    @Test
    void shouldReturnNotFoundWhenCreatingAccountForMissingUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(bankAccountService.createBankAccount(userId, request()))
                .thenThrow(new EntityNotFoundException("User not found: " + userId));

        mockMvc.perform(post("/api/users/{userId}/bank-accounts", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestBody()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User not found: " + userId));

        verify(bankAccountService).createBankAccount(userId, request());
    }

    @Test
    void shouldListBankAccountsForUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(bankAccountService.getBankAccounts(userId)).thenReturn(List.of(response(userId)));

        mockMvc.perform(get("/api/users/{userId}/bank-accounts", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Main account"))
                .andExpect(jsonPath("$[0].userId").value(userId.toString()));

        verify(bankAccountService).getBankAccounts(userId);
    }

    @Test
    void shouldGetBankAccountForUser() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        when(bankAccountService.getBankAccount(userId, bankAccountId))
                .thenReturn(response(bankAccountId, userId));

        mockMvc.perform(get("/api/users/{userId}/bank-accounts/{bankAccountId}", userId, bankAccountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bankAccountId.toString()))
                .andExpect(jsonPath("$.name").value("Main account"))
                .andExpect(jsonPath("$.userId").value(userId.toString()));

        verify(bankAccountService).getBankAccount(userId, bankAccountId);
    }

    @Test
    void shouldReturnNotFoundWhenAccountDoesNotBelongToUser() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        when(bankAccountService.getBankAccount(userId, bankAccountId))
                .thenThrow(new EntityNotFoundException("Bank account not found for user: " + bankAccountId));

        mockMvc.perform(get("/api/users/{userId}/bank-accounts/{bankAccountId}", userId, bankAccountId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(
                        "Bank account not found for user: " + bankAccountId));

        verify(bankAccountService).getBankAccount(userId, bankAccountId);
    }

    @Test
    void shouldUpdateBankAccountForUser() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        BankAccountResponse response = new BankAccountResponse(
                bankAccountId,
                "Main account",
                "Bank",
                BigDecimal.valueOf(125.5),
                BigDecimal.valueOf(125.5),
                Instant.parse("2026-11-15T12:00:00Z"),
                Context.PERSONAL,
                userId);
        when(bankAccountService.updateBankAccount(userId, bankAccountId, request()))
                .thenReturn(response);

        mockMvc.perform(put("/api/users/{userId}/bank-accounts/{bankAccountId}", userId, bankAccountId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Main account",
                                  "financialInstitution": "Bank",
                                  "initialBalance": 125.5,
                                  "context": "PERSONAL"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bankAccountId.toString()))
                .andExpect(jsonPath("$.initialBalanceUpdatedAt").value("2026-11-15T12:00:00Z"));

        verify(bankAccountService).updateBankAccount(userId, bankAccountId, request());
    }

    @Test
    void shouldRejectInvalidUpdateRequest() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();

        mockMvc.perform(put("/api/users/{userId}/bank-accounts/{bankAccountId}", userId, bankAccountId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Main account",
                                  "financialInstitution": "Banco",
                                  "initialBalance": 125.5
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("context: must not be null"));

        verifyNoInteractions(bankAccountService);
    }

    @Test
    void shouldDeleteBankAccountForUser() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();

        mockMvc.perform(delete("/api/users/{userId}/bank-accounts/{bankAccountId}", userId, bankAccountId))
                .andExpect(status().isNoContent());

        verify(bankAccountService).deleteBankAccount(userId, bankAccountId);
    }

    private BankAccountCreateRequest request() {
        return new BankAccountCreateRequest(
                "Main account",
                "Bank",
                BigDecimal.valueOf(125.5),
                Context.PERSONAL);
    }

    private BankAccountResponse response(UUID userId) {
        return response(UUID.randomUUID(), userId);
    }

    private BankAccountResponse response(UUID bankAccountId, UUID userId) {
        return new BankAccountResponse(
                bankAccountId,
                "Main account",
                "Bank",
                BigDecimal.valueOf(125.5),
                BigDecimal.valueOf(125.5),
                Instant.parse("2026-11-15T12:00:00Z"),
                Context.PERSONAL,
                userId);
    }

    private String validRequestBody() {
        return """
                {
                  "name": "Main account",
                  "financialInstitution": "Bank",
                  "initialBalance": 125.5,
                  "context": "PERSONAL"
                }
                """;
    }
}
