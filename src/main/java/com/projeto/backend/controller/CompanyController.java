package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.CompanyCreateRequest;
import com.projeto.backend.dto.CompanyResponse;
import com.projeto.backend.services.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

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
        CompanyResponse response;
        try {
            response = companyService.createCompany(userId, request);
        } catch (EntityNotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{companyId}")
    @Loggable
    @Operation(summary = "Atualiza uma empresa do usuário")
    public ResponseEntity<CompanyResponse> updateCompany(
            @PathVariable UUID userId,
            @PathVariable UUID companyId,
            @Valid @RequestBody CompanyCreateRequest request) {
        try {
            return ResponseEntity.ok(companyService.updateCompany(userId, companyId, request));
        } catch (EntityNotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage(), exception);
        }
    }
}
