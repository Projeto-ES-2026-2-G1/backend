package com.projeto.backend.security;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.services.AccessTokenService;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DpopAuthenticationFilterIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";
    private static final String ME_URL = "http://localhost/api/auth/me";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private AccessTokenService accessTokenService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final DpopTestSupport device = new DpopTestSupport();
    private User user;
    private String token;

    @BeforeEach
    void setUp() {
        user = users.saveAndFlush(new User(
                String.format("%011d", ThreadLocalRandom.current().nextLong(100_000_000_000L)),
                "Usuário do Filtro",
                PASSWORD_HASH,
                UUID.randomUUID() + "@example.com",
                null));
        token = accessTokenService.issueToken(user.getId(), device.binding()).token();
    }

    @AfterEach
    void cleanUp() {
        users.deleteById(user.getId());
    }

    @Test
    void shouldAllowTokenAndProofFromSameDevice() throws Exception {
        mockMvc.perform(get("/api/auth/me").with(device.authorization(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()));
    }

    @Test
    void shouldRejectRequestWithoutAuthorization() throws Exception {
        expectUnauthorized(mockMvc.perform(get("/api/auth/me")));
    }

    @Test
    void shouldRejectBearerScheme() throws Exception {
        expectUnauthorized(mockMvc.perform(get("/api/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(DpopProofService.DPOP_HEADER, device.proof("GET", ME_URL, token))));
    }

    @Test
    void shouldRejectTokenWithoutProof() throws Exception {
        expectUnauthorized(mockMvc.perform(get("/api/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "DPoP " + token)));
    }

    @Test
    void shouldRejectTokenUsedFromAnotherDevice() throws Exception {
        DpopTestSupport attackerDevice = new DpopTestSupport();

        expectUnauthorized(mockMvc.perform(get("/api/auth/me").with(attackerDevice.authorization(token))));
    }

    @Test
    void shouldRejectProofBoundToAnotherToken() throws Exception {
        expectUnauthorized(mockMvc.perform(get("/api/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "DPoP " + token)
                .header(DpopProofService.DPOP_HEADER, device.proof("GET", ME_URL, "another-token"))));
    }

    @Test
    void shouldRejectProofForAnotherUrl() throws Exception {
        expectUnauthorized(mockMvc.perform(get("/api/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "DPoP " + token)
                .header(DpopProofService.DPOP_HEADER,
                        device.proof("GET", "http://localhost/api/auth/users/" + user.getId(), token))));
    }

    @Test
    void shouldRejectReplayedProof() throws Exception {
        String proof = device.proof("GET", ME_URL, token);

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "DPoP " + token)
                        .header(DpopProofService.DPOP_HEADER, proof))
                .andExpect(status().isOk());
        expectUnauthorized(mockMvc.perform(get("/api/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "DPoP " + token)
                .header(DpopProofService.DPOP_HEADER, proof)));
    }

    @Test
    void shouldRejectMultipleDpopHeaders() throws Exception {
        expectUnauthorized(mockMvc.perform(get("/api/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "DPoP " + token)
                .header(DpopProofService.DPOP_HEADER,
                        device.proof("GET", ME_URL, token),
                        device.proof("GET", ME_URL, token))));
    }

    @Test
    void shouldRejectIdleExpiredToken() throws Exception {
        jdbcTemplate.update(
                "UPDATE access_tokens SET last_requested_at = now() - INTERVAL '31 minutes' WHERE user_id = ?",
                user.getId());

        expectUnauthorized(mockMvc.perform(get("/api/auth/me").with(device.authorization(token))));
    }

    @Test
    void shouldRejectTokenOfRemovedDevice() throws Exception {
        jdbcTemplate.update("DELETE FROM devices WHERE user_id = ?", user.getId());

        expectUnauthorized(mockMvc.perform(get("/api/auth/me").with(device.authorization(token))));
    }

    @Test
    void shouldProtectUnmappedRoutes() throws Exception {
        expectUnauthorized(mockMvc.perform(get("/api/unknown")));
    }

    @Test
    void shouldKeepPublicRoutesAndPreflightOpen() throws Exception {
        mockMvc.perform(get("/api/health")).andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
        mockMvc.perform(options("/api/auth/me")).andExpect(status().isOk());
    }

    private static void expectUnauthorized(ResultActions result) throws Exception {
        result.andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "DPoP algs=\"ES256\""))
                .andExpect(content().json("{\"error\":\"Unauthorized\"}", JsonCompareMode.STRICT));
    }
}
