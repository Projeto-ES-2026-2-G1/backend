package com.projeto.backend.controller;

import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.dto.UserRegistrationRequest;
import com.projeto.backend.dto.UserRegistrationResponse;
import com.projeto.backend.dto.UserResponse;
import com.projeto.backend.exception.ApiExceptionHandler;
import com.projeto.backend.exception.DuplicateUserException;
import com.projeto.backend.exception.InvalidCredentialsException;
import com.projeto.backend.exception.InvalidDpopProofException;
import com.projeto.backend.security.AuthenticatedPrincipal;
import com.projeto.backend.security.DeviceBinding;
import com.projeto.backend.security.DpopProofService;
import com.projeto.backend.services.AuthService;
import com.projeto.backend.services.UserService;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(ApiExceptionHandler.class)
class AuthControllerTest {

    private static final DeviceBinding DEVICE = new DeviceBinding("a".repeat(43), "JUnit");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private DpopProofService dpopProofService;

    @BeforeEach
    void setUp() {
        when(dpopProofService.bindDevice(any())).thenReturn(DEVICE);
    }

    @Test
    void shouldRegisterUserAndReturnCreated() throws Exception {
        UUID userId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-10-25T12:00:00Z");
        when(userService.register(any(UserRegistrationRequest.class), eq(DEVICE)))
                .thenReturn(new UserRegistrationResponse(userId, "session-token", createdAt));

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "document": "12345678901",
                                  "name": "Maria Silva",
                                  "password": "password123",
                                  "email": "maria@example.com",
                                  "phone": "83999999999"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.token").value("session-token"))
                .andExpect(jsonPath("$.createdAt").value("2026-10-25T12:00:00Z"));
    }

    @Test
    void shouldRegisterUserWithoutDocument() throws Exception {
        UUID firstUserId = UUID.randomUUID();
        UUID secondUserId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-10-25T12:00:00Z");
        when(userService.register(any(UserRegistrationRequest.class), eq(DEVICE)))
                .thenReturn(new UserRegistrationResponse(firstUserId, "token-1", createdAt))
                .thenReturn(new UserRegistrationResponse(secondUserId, "token-2", createdAt));

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Maria Sem Documento",
                                  "password": "password123",
                                  "email": "maria.nodoc@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(firstUserId.toString()))
                .andExpect(jsonPath("$.token").value("token-1"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "document": "",
                                  "name": "Joao Documento Vazio",
                                  "password": "password123",
                                  "email": "joao.blankdoc@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(secondUserId.toString()))
                .andExpect(jsonPath("$.token").value("token-2"));
    }

    @Test
    void shouldRejectInvalidNonBlankDocument() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "document": "123",
                                  "name": "Maria Silva",
                                  "password": "password123",
                                  "email": "maria@example.com"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("document")));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnConflictWhenRegisteringDuplicateUser() throws Exception {
        when(userService.register(any(UserRegistrationRequest.class), eq(DEVICE)))
                .thenThrow(new DuplicateUserException("Document already registered"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "document": "12345678901",
                                  "name": "Maria Silva",
                                  "password": "password123",
                                  "email": "maria@example.com",
                                  "phone": "83999999999"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Document already registered"));
    }

    @Test
    void shouldGetUserById() throws Exception {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-25T12:00:00Z");
        when(userService.getUserById(userId))
                .thenReturn(new UserResponse(
                        userId, "12345678901", "Maria Silva", "maria@example.com", "83999999999", now, now));

        mockMvc.perform(get("/api/auth/users/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.document").value("12345678901"))
                .andExpect(jsonPath("$.email").value("maria@example.com"));
    }

    @Test
    void shouldReturnNotFoundWhenUserByIdDoesNotExist() throws Exception {
        UUID userId = UUID.randomUUID();
        when(userService.getUserById(userId))
                .thenThrow(new EntityNotFoundException("User not found: " + userId));

        mockMvc.perform(get("/api/auth/users/{userId}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User not found: " + userId));
    }

    @Test
    void shouldGetAuthenticatedUser() throws Exception {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-25T12:00:00Z");
        when(userService.getUserById(userId))
                .thenReturn(new UserResponse(
                        userId, "12345678901", "Maria Silva", "maria@example.com", null, now, now));

        mockMvc.perform(get("/api/auth/me")
                        .requestAttr(AuthenticatedPrincipal.REQUEST_ATTRIBUTE,
                                new AuthenticatedPrincipal(userId, UUID.randomUUID())))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("maria@example.com"));
    }

    @Test
    void shouldReturnTokenOnValidCredentials() throws Exception {
        Instant createdAt = Instant.parse("2026-10-25T12:00:00Z");
        when(authService.login("12345678901", "senha123", DEVICE))
                .thenReturn(new AccessTokenIssueResponse("secret-token", createdAt));

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"identifier\":\"12345678901\",\"password\":\"senha123\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.token").value("secret-token"))
                .andExpect(jsonPath("$.createdAt").value("2026-10-25T12:00:00Z"))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(authService).login("12345678901", "senha123", DEVICE);
    }

    @Test
    void shouldReturnUnauthorizedForInvalidCredentials() throws Exception {
        when(authService.login("12345678901", "wrong-password", DEVICE))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"identifier\":\"12345678901\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid credentials"))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    void shouldReturnUnauthorizedWhenLoginProofIsInvalid() throws Exception {
        when(dpopProofService.bindDevice(any())).thenThrow(new InvalidDpopProofException("htm mismatch"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"identifier\":\"12345678901\",\"password\":\"senha123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid DPoP proof"))
                .andExpect(jsonPath("$.token").doesNotExist());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldReturnUnauthorizedWhenRegistrationProofIsInvalid() throws Exception {
        when(dpopProofService.bindDevice(any())).thenThrow(new InvalidDpopProofException("missing or oversized proof"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "document": "12345678901",
                                  "name": "Maria Silva",
                                  "password": "password123",
                                  "email": "maria@example.com",
                                  "phone": "83999999999"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid DPoP proof"));

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectBlankIdentifier() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"identifier\":\" \",\"password\":\"senha123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("identifier: must not be blank"));

        verifyNoInteractions(authService);
    }

    @Test
    void shouldRejectBlankPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"identifier\":\"12345678901\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("password: must not be blank"));

        verifyNoInteractions(authService);
    }

    @Test
    void shouldReturnBadRequestForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Request validation failed"));

        verifyNoInteractions(authService);
    }

    @Test
    void shouldRejectRequestWithoutFields() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("identifier"),
                        org.hamcrest.Matchers.containsString("password"))));

        verifyNoInteractions(authService);
    }
}
