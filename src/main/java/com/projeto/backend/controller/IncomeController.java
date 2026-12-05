package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.dto.IncomeResponse;
import com.projeto.backend.services.IncomeService;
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
@RequestMapping("/api/users/{userId}/incomes")
@Tag(name = "Incomes", description = "Gerenciamento das receitas (entradas financeiras) dos usuários")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @PostMapping
    @Loggable
    @Operation(summary = "Cadastra uma nova receita manual para o usuário")
    public ResponseEntity<IncomeResponse> createIncome(
            @PathVariable UUID userId,
            @Valid @RequestBody IncomeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incomeService.createIncome(userId, request));
    }

    @GetMapping
    @Loggable
    @Operation(summary = "Lista todas as receitas do usuário")
    public ResponseEntity<List<IncomeResponse>> getIncomes(@PathVariable UUID userId) {
        return ResponseEntity.ok(incomeService.getIncomes(userId));
    }

    @GetMapping("/{incomeId}")
    @Loggable
    @Operation(summary = "Busca uma receita específica do usuário pelo ID")
    public ResponseEntity<IncomeResponse> getIncome(
            @PathVariable UUID userId,
            @PathVariable UUID incomeId) {
        return ResponseEntity.ok(incomeService.getIncome(userId, incomeId));
    }

    @PutMapping("/{incomeId}")
    @Loggable
    @Operation(summary = "Atualiza os dados de uma receita do usuário")
    public ResponseEntity<IncomeResponse> updateIncome(
            @PathVariable UUID userId,
            @PathVariable UUID incomeId,
            @Valid @RequestBody IncomeRequest request) {
        return ResponseEntity.ok(incomeService.updateIncome(userId, incomeId, request));
    }

    @DeleteMapping("/{incomeId}")
    @Loggable
    @Operation(summary = "Exclui uma receita do usuário e reverte o saldo da conta")
    public ResponseEntity<Void> deleteIncome(
            @PathVariable UUID userId,
            @PathVariable UUID incomeId) {
        incomeService.deleteIncome(userId, incomeId);
        return ResponseEntity.noContent().build();
    }
}