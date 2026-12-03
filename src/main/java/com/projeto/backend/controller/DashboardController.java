package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.DashboardQuery;
import com.projeto.backend.dto.DashboardResponse;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.TransactionType;
import com.projeto.backend.services.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}/dashboard")
@Tag(name = "Dashboard", description = "Métricas consolidadas das finanças pessoais e da empresa")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Loggable
    @Operation(
            summary = "Retorna as métricas do dashboard",
            description = "Saldos por contexto, receitas, despesas e resultado do período, retiradas da empresa "
                    + "para uso pessoal, totais por categoria, fluxo de caixa dos últimos 6 meses e últimos "
                    + "lançamentos. Sem período informado, usa o mês atual.")
    @ApiResponse(responseCode = "200", description = "Métricas calculadas")
    @ApiResponse(responseCode = "400", description = "Parâmetro em formato inválido")
    @ApiResponse(responseCode = "404", description = "Conta bancária não encontrada para o usuário")
    @ApiResponse(responseCode = "422", description = "Data inicial depois da data final")
    public ResponseEntity<DashboardResponse> getDashboard(
            @PathVariable UUID userId,
            @Parameter(description = "Início do período (AAAA-MM-DD); padrão: primeiro dia do mês atual")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Fim do período (AAAA-MM-DD); padrão: último dia do mês atual")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Contexto dos lançamentos; vazio para todos")
            @RequestParam(required = false) Context context,
            @Parameter(description = "Tipo dos lançamentos; vazio para receitas e despesas")
            @RequestParam(required = false) TransactionType type,
            @Parameter(description = "Nome da categoria, sem diferenciar maiúsculas")
            @RequestParam(required = false) String category,
            @Parameter(description = "Restringe a uma conta bancária do usuário")
            @RequestParam(required = false) UUID bankAccountId) {
        DashboardQuery query = new DashboardQuery(startDate, endDate, context, type, category, bankAccountId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(dashboardService.getDashboard(userId, query));
    }
}
