package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.DatabaseHealthResponse;
import com.projeto.backend.services.DatabaseHealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Health Check", description = "Monitoramento do status de saúde da aplicação")
public class HealthController {

    private final DatabaseHealthService databaseHealthService;

    public HealthController(DatabaseHealthService databaseHealthService) {
        this.databaseHealthService = databaseHealthService;
    }

    @GetMapping
    @Loggable
    @Operation(summary = "Verifica a disponibilidade da API", description = "Retorna o status operacional do backend")
    public ResponseEntity<Map<String, String>> checkHealth() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    @GetMapping("/db")
    @Loggable
    @Operation(
            summary = "Verifica a conectividade com o banco de dados",
            description = "Executa SELECT 1 via pool Hikari; retorna UP ou 503 DOWN"
    )
    public ResponseEntity<DatabaseHealthResponse> checkDatabaseHealth() {
        DatabaseHealthResponse response = databaseHealthService.checkHealth();
        if ("UP".equals(response.status())) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
}
