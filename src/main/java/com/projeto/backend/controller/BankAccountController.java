package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.BankAccountCreateRequest;
import com.projeto.backend.dto.BankAccountResponse;
import com.projeto.backend.services.BankAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}/bank-accounts")
@Tag(name = "Bank Accounts", description = "Gerenciamento das contas bancárias dos usuários")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @PostMapping
    @Loggable
    @Operation(summary = "Cadastra uma conta bancária para o usuário")
    public ResponseEntity<BankAccountResponse> createBankAccount(
            @PathVariable UUID userId,
            @Valid @RequestBody BankAccountCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bankAccountService.createBankAccount(userId, request));
    }

    @GetMapping
    @Loggable
    @Operation(summary = "Lista as contas bancárias do usuário")
    public ResponseEntity<List<BankAccountResponse>> getBankAccounts(@PathVariable UUID userId) {
        return ResponseEntity.ok(bankAccountService.getBankAccounts(userId));
    }

    @GetMapping("/{bankAccountId}")
    @Loggable
    @Operation(summary = "Busca uma conta bancária do usuário")
    public ResponseEntity<BankAccountResponse> getBankAccount(
            @PathVariable UUID userId,
            @PathVariable UUID bankAccountId) {
        return ResponseEntity.ok(bankAccountService.getBankAccount(userId, bankAccountId));
    }

    @PutMapping("/{bankAccountId}")
    @Loggable
    @Operation(summary = "Atualiza uma conta bancária do usuário")
    public ResponseEntity<BankAccountResponse> updateBankAccount(
            @PathVariable UUID userId,
            @PathVariable UUID bankAccountId,
            @Valid @RequestBody BankAccountCreateRequest request) {
        return ResponseEntity.ok(bankAccountService.updateBankAccount(userId, bankAccountId, request));
    }

    @DeleteMapping("/{bankAccountId}")
    @Loggable
    @Operation(summary = "Exclui uma conta bancária do usuário")
    public ResponseEntity<Void> deleteBankAccount(
            @PathVariable UUID userId,
            @PathVariable UUID bankAccountId) {
        bankAccountService.deleteBankAccount(userId, bankAccountId);
        return ResponseEntity.noContent().build();
    }
}
