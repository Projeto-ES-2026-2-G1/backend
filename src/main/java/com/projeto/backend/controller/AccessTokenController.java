package com.projeto.backend.controller;

import com.projeto.backend.dto.AccessTokenRedeemRequest;
import com.projeto.backend.dto.AccessTokenIssueRequest;
import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.dto.AccessTokenRedemptionResponse;
import com.projeto.backend.model.User;
import com.projeto.backend.services.AccessTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/access-tokens")
@Tag(name = "Access Tokens", description = "Emissão e resgate de tokens de acesso")
public class AccessTokenController {

    private final AccessTokenService accessTokenService;

    public AccessTokenController(AccessTokenService accessTokenService) {
        this.accessTokenService = accessTokenService;
    }

    // SECURITY: anyone can request a token for any user until authentication and authorization are implemented.
    @PostMapping
    @Operation(
            summary = "Emite um token para um usuário",
            description = "ATENÇÃO: autenticação precisa ser implementada para restringir o acesso a este endpoint.")
    public ResponseEntity<AccessTokenIssueResponse> issue(
            @Valid @RequestBody AccessTokenIssueRequest request) {
        AccessTokenIssueResponse response = accessTokenService.issueToken(request.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/redeem")
    @Operation(summary = "Resgata um token e retorna o ID do usuário associado")
    public ResponseEntity<AccessTokenRedemptionResponse> redeem(
            @Valid @RequestBody AccessTokenRedeemRequest request) {
        User user = accessTokenService.retrieveUser(request.token());
        return ResponseEntity.ok(new AccessTokenRedemptionResponse(user.getId()));
    }
}
