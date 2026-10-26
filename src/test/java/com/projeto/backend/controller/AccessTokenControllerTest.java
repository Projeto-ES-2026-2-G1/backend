package com.projeto.backend.controller;

import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.exception.ApiExceptionHandler;
import com.projeto.backend.exception.InvalidAccessTokenException;
import com.projeto.backend.services.AccessTokenService;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccessTokenController.class)
@Import(ApiExceptionHandler.class)
class AccessTokenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccessTokenService accessTokenService;

    @Test
    void shouldIssueTokenForUser() throws Exception {
        UUID userId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-10-16T21:00:00Z");
        when(accessTokenService.issueToken(userId))
                .thenReturn(new AccessTokenIssueResponse("secret-token", createdAt));

        mockMvc.perform(post("/api/access-tokens")
                        .contentType("application/json")
                        .content("{\"userId\":\"" + userId + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("secret-token"))
                .andExpect(jsonPath("$.createdAt").value("2026-10-16T21:00:00Z"));

        verify(accessTokenService).issueToken(userId);
    }

    @Test
    void shouldRejectIssueRequestWithoutUserId() throws Exception {
        mockMvc.perform(post("/api/access-tokens")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Request validation failed"));
    }

    @Test
    void shouldRedeemTokenAndReturnAssociatedUserId() throws Exception {
        UUID userId = UUID.randomUUID();
        when(accessTokenService.retrieveUserId("secret-token")).thenReturn(userId);

        mockMvc.perform(post("/api/access-tokens/redeem")
                        .contentType("application/json")
                        .content("{\"token\":\"secret-token\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(accessTokenService).retrieveUserId("secret-token");
    }

    @Test
    void shouldReturnUnauthorizedForInvalidToken() throws Exception {
        when(accessTokenService.retrieveUserId("bad-token")).thenThrow(new InvalidAccessTokenException());

        mockMvc.perform(post("/api/access-tokens/redeem")
                        .contentType("application/json")
                        .content("{\"token\":\"bad-token\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Access token is invalid or expired"));
    }

    @Test
    void shouldRejectBlankTokenRequest() throws Exception {
        mockMvc.perform(post("/api/access-tokens/redeem")
                        .contentType("application/json")
                        .content("{\"token\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Request validation failed"));
    }
}
