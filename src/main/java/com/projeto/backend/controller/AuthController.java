package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.dto.LoginRequest;
import com.projeto.backend.dto.UserRegistrationRequest;
import com.projeto.backend.dto.UserRegistrationResponse;
import com.projeto.backend.dto.UserResponse;
import com.projeto.backend.security.AuthenticatedPrincipal;
import com.projeto.backend.security.DpopProofService;
import com.projeto.backend.services.AuthService;
import com.projeto.backend.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Registro, resgate e autenticação de usuários")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final DpopProofService dpopProofService;

    public AuthController(AuthService authService, UserService userService, DpopProofService dpopProofService) {
        this.authService = authService;
        this.userService = userService;
        this.dpopProofService = dpopProofService;
    }

    @PostMapping("/register")
    @Loggable
    @Operation(
            summary = "Registra um novo usuário",
            description = "Cadastra um novo usuário com CPF/CNPJ (opcional), nome, senha, e-mail e telefone "
                    + "e retorna o ID do usuário e o token de sessão.")
    @Parameter(in = ParameterIn.HEADER, name = DpopProofService.DPOP_HEADER, required = true,
            description = "Prova DPoP (JWT ES256) sem a claim ath")
    @ApiResponse(responseCode = "201", description = "Usuário registrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Requisição inválida")
    @ApiResponse(responseCode = "401", description = "Prova DPoP inválida")
    @ApiResponse(responseCode = "409", description = "CPF/CNPJ ou e-mail já cadastrado")
    public ResponseEntity<UserRegistrationResponse> register(
            @Valid @RequestBody UserRegistrationRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(userService.register(request, dpopProofService.bindDevice(httpRequest)));
    }

    @PostMapping("/login")
    @Operation(
            summary = "Autentica um usuário",
            description = "Valida CPF/CNPJ ou e-mail e senha e emite um token de sessão.")
    @Parameter(in = ParameterIn.HEADER, name = DpopProofService.DPOP_HEADER, required = true,
            description = "Prova DPoP (JWT ES256) sem a claim ath")
    @ApiResponse(responseCode = "400", description = "Requisição inválida")
    @ApiResponse(responseCode = "401", description = "Credenciais ou prova DPoP inválidas")
    public ResponseEntity<AccessTokenIssueResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(authService.login(
                        request.identifier(),
                        request.password(),
                        dpopProofService.bindDevice(httpRequest)));
    }

    @GetMapping("/users/{userId}")
    @Loggable
    @Operation(summary = "Resgata os dados de um usuário registrado pelo ID")
    @ApiResponse(responseCode = "200", description = "Usuário encontrado")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @GetMapping("/me")
    @Loggable
    @Operation(summary = "Retorna os dados do usuário autenticado")
    @ApiResponse(responseCode = "200", description = "Usuário autenticado retornado com sucesso")
    @ApiResponse(responseCode = "401", description = "Token ou prova DPoP inválidos")
    public ResponseEntity<UserResponse> getAuthenticatedUser(
            @RequestAttribute(AuthenticatedPrincipal.REQUEST_ATTRIBUTE) AuthenticatedPrincipal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(userService.getUserById(principal.userId()));
    }
}