package com.projeto.backend.controller;

import com.projeto.backend.dto.AccessTokenRedeemRequest;
import com.projeto.backend.dto.AccessTokenRedemptionResponse;
import com.projeto.backend.services.AccessTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/access-tokens")
@Tag(name = "Access Tokens", description = "Resgate de tokens de acesso")
public class AccessTokenController {

    private final AccessTokenService accessTokenService;

    public AccessTokenController(AccessTokenService accessTokenService) {
        this.accessTokenService = accessTokenService;
    }

    @PostMapping("/redeem")
    @Operation(summary = "Resgata um token e retorna o ID do usuário associado")
    public ResponseEntity<AccessTokenRedemptionResponse> redeem(
            @Valid @RequestBody AccessTokenRedeemRequest request) {
        return ResponseEntity.ok(
                new AccessTokenRedemptionResponse(accessTokenService.retrieveUserId(request.token())));
    }
}
