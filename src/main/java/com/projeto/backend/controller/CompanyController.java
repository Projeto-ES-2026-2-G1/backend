package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.CompanyCreateRequest;
import com.projeto.backend.dto.CompanyResponse;
import com.projeto.backend.services.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}/companies")
@Tag(name = "Companies", description = "Cadastro de empresas dos usuários")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping
    @Loggable
    @Operation(summary = "Cadastra uma empresa para o usuário")
    public ResponseEntity<CompanyResponse> createCompany(
            @PathVariable UUID userId,
            @Valid @RequestBody CompanyCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createCompany(userId, request));
    }

    @GetMapping
    @Loggable
    @Operation(summary = "Lista as empresas cadastradas do usuário")
    public ResponseEntity<List<CompanyResponse>> getCompanies(@PathVariable UUID userId) {
        return ResponseEntity.ok(companyService.getCompanies(userId));
    }

    @GetMapping("/{companyId}")
    @Loggable
    @Operation(summary = "Busca uma empresa do usuário")
    public ResponseEntity<CompanyResponse> getCompany(
            @PathVariable UUID userId,
            @PathVariable UUID companyId) {
        return ResponseEntity.ok(companyService.getCompany(userId, companyId));
    }

    @PutMapping("/{companyId}")
    @Loggable
    @Operation(summary = "Atualiza uma empresa do usuário")
    public ResponseEntity<CompanyResponse> updateCompany(
            @PathVariable UUID userId,
            @PathVariable UUID companyId,
            @Valid @RequestBody CompanyCreateRequest request) {
        return ResponseEntity.ok(companyService.updateCompany(userId, companyId, request));
    }
}
