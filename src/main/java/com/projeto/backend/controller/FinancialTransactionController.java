package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.CsvImportConfirmRequest;
import com.projeto.backend.dto.CsvTransactionPreviewResponse;
import com.projeto.backend.dto.ExpenseRequest;
import com.projeto.backend.dto.ExpenseResponse;
import com.projeto.backend.dto.IncomeRequest;
import com.projeto.backend.dto.IncomeResponse;
import com.projeto.backend.services.CsvImportService;
import com.projeto.backend.services.ExpenseService;
import com.projeto.backend.services.IncomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users/{userId}/transactions")
@Tag(name = "Financial Transactions", description = "Gestão e importação de Receitas e Despesas")
public class FinancialTransactionController {

    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final CsvImportService csvImportService;

    public FinancialTransactionController(
            IncomeService incomeService,
            ExpenseService expenseService,
            CsvImportService csvImportService) {
        this.incomeService = incomeService;
        this.expenseService = expenseService;
        this.csvImportService = csvImportService;
    }

    @PostMapping(value = "/import/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Loggable
    @Operation(summary = "Lê um arquivo CSV de extrato e retorna um preview das movimentações encontradas")
    public ResponseEntity<CsvTransactionPreviewResponse> previewCsvImport(
            @PathVariable UUID userId,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(csvImportService.parseCsvFile(file));
    }

    @PostMapping("/import/confirm")
    @Loggable
    @Operation(summary = "Recebe os dados revisados do CSV pelo frontend e salva definitivamente no banco")
    public ResponseEntity<Void> confirmCsvImport(
            @PathVariable UUID userId,
            @Valid @RequestBody CsvImportConfirmRequest request) {

        for (IncomeRequest income : request.incomes()) {
            incomeService.createIncome(userId, income);
        }

        for (ExpenseRequest expense : request.expenses()) {
            expenseService.createExpense(userId, expense);
        }

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}