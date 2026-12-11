package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.ExpenseResponse;
import com.projeto.backend.services.ExpenseService;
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
@RequestMapping("/api/users/{userId}/expenses")
@Tag(name = "Expenses", description = "Gerenciamento das despesas (saídas financeiras) dos usuários")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    @Loggable
    @Operation(summary = "Cadastra uma nova despesa manual para o usuário")
    public ResponseEntity<ExpenseResponse> createExpense(
            @PathVariable UUID userId,
            @Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(userId, request));
    }

    @GetMapping
    @Loggable
    @Operation(summary = "Lista todas as despesas do usuário")
    public ResponseEntity<List<ExpenseResponse>> getExpenses(@PathVariable UUID userId) {
        return ResponseEntity.ok(expenseService.getExpenses(userId));
    }

    @GetMapping("/{expenseId}")
    @Loggable
    @Operation(summary = "Busca uma despesa específica do usuário pelo ID")
    public ResponseEntity<ExpenseResponse> getExpense(
            @PathVariable UUID userId,
            @PathVariable UUID expenseId) {
        return ResponseEntity.ok(expenseService.getExpense(userId, expenseId));
    }

    @PutMapping("/{expenseId}")
    @Loggable
    @Operation(summary = "Atualiza os dados de uma despesa do usuário")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @PathVariable UUID userId,
            @PathVariable UUID expenseId,
            @Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.ok(expenseService.updateExpense(userId, expenseId, request));
    }

    @DeleteMapping("/{expenseId}")
    @Loggable
    @Operation(summary = "Exclui uma despesa do usuário e reverte o saldo da conta")
    public ResponseEntity<Void> deleteExpense(
            @PathVariable UUID userId,
            @PathVariable UUID expenseId) {
        expenseService.deleteExpense(userId, expenseId);
        return ResponseEntity.noContent().build();
    }
}