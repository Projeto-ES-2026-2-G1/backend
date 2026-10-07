package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Health Check", description = "Monitoramento do status de saúde da aplicação")
public class HealthController {

    @GetMapping
    @Loggable
    @Operation(summary = "Verifica a disponibilidade da API", description = "Retorna o status operacional do backend")
    public ResponseEntity<Map<String, String>> checkHealth() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
