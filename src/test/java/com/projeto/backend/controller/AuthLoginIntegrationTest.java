package com.projeto.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.AccessTokenRepository;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.security.DpopProofService;
import com.projeto.backend.security.DpopTestSupport;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
// O container do Testcontainers é compartilhado entre as classes; cada teste
// usa dados únicos e o @AfterEach remove os usuários criados (os tokens saem
// por ON DELETE CASCADE), sem depender de rollback transacional.
class AuthLoginIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD = "senha123";
    private static final String WRONG_PASSWORD = "senha-errada";
    // Hash BCrypt de "senha123" com custo 10, gerado fora do encoder sob teste.
    private static final String PASSWORD_HASH =
            "$2a$10$8K8YViqza84d7zLBdnN2y.G2nJkZ4qcL03YWVwpzmkdhzfUemXsUa";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccessTokenRepository accessTokenRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final DpopTestSupport device = new DpopTestSupport();

    private final List<UUID> createdUserIds = new ArrayList<>();
    private final List<String> createdTokenHashes = new ArrayList<>();

    @AfterEach
    void cleanUpCreatedUsers() {
        if (createdUserIds.isEmpty()) {
            return;
        }

        List<UUID> userIds = List.copyOf(createdUserIds);
        List<String> tokenHashes = List.copyOf(createdTokenHashes);
        try {
            userRepository.deleteAllById(userIds);

            for (UUID userId : userIds) {
                assertTrue(userRepository.findById(userId).isEmpty(),
                        "usuário de teste deveria ter sido removido: " + userId);
            }
            for (String tokenHash : tokenHashes) {
                assertTrue(accessTokenRepository.findByTokenHash(tokenHash).isEmpty(),
                        "token de teste deveria ter sido removido: " + tokenHash);
            }
        } finally {
            createdUserIds.clear();
            createdTokenHashes.clear();
        }
    }

    @Test
    void shouldLoginByDocumentAndUseToken() throws Exception {
        User user = seedUser("11122233344", "login.cpf@example.com");

        MvcResult login = login(user.getDocument(), PASSWORD);

        assertEquals(200, login.getResponse().getStatus());
        JsonNode body = objectMapper.readTree(login.getResponse().getContentAsString());
        assertFalse(body.get("token").asText().isBlank());
        assertFalse(body.get("createdAt").asText().isBlank());
        assertFalse(body.has("password"));

        mockMvc.perform(get("/api/auth/me").with(device.authorization(body.get("token").asText())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()));
    }

    @Test
    void shouldLoginByCnpjAndUseToken() throws Exception {
        User user = seedUser("44555666777788", "login.cnpj@example.com");

        MvcResult login = login(user.getDocument(), PASSWORD);

        assertEquals(200, login.getResponse().getStatus());
        JsonNode body = objectMapper.readTree(login.getResponse().getContentAsString());
        assertFalse(body.get("token").asText().isBlank());

        mockMvc.perform(get("/api/auth/me").with(device.authorization(body.get("token").asText())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()));
    }

    @Test
    void shouldLoginByEmail() throws Exception {
        User user = seedUser("22233344455", "login.email@example.com");

        MvcResult login = login(user.getEmail(), PASSWORD);

        assertEquals(200, login.getResponse().getStatus());
        JsonNode body = objectMapper.readTree(login.getResponse().getContentAsString());
        assertFalse(body.get("token").asText().isBlank());
    }

    @Test
    void shouldLoginByEmailForUserWithoutDocument() throws Exception {
        User user = seedUser(null, "login.nodoc@example.com");

        MvcResult login = login(user.getEmail(), PASSWORD);

        assertEquals(200, login.getResponse().getStatus());
        JsonNode body = objectMapper.readTree(login.getResponse().getContentAsString());
        String token = body.get("token").asText();
        assertFalse(token.isBlank());

        mockMvc.perform(get("/api/auth/me").with(device.authorization(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.email").value("login.nodoc@example.com"))
                .andExpect(jsonPath("$.document").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void shouldRejectEmailWithDifferentCase() throws Exception {
        seedUser("55566677788899", "login.case@example.com");

        MvcResult login = login("LOGIN.CASE@EXAMPLE.COM", PASSWORD);

        assertEquals(401, login.getResponse().getStatus());
        assertEquals("{\"error\":\"Invalid credentials\"}", login.getResponse().getContentAsString());
        assertTrue(createdTokenHashes.isEmpty());
    }

    @Test
    void shouldReturnIdenticalUnauthorizedBodyForWrongPasswordAndUnknownIdentifier() throws Exception {
        User user = seedUser("33344455566", "login.fail@example.com");

        MvcResult wrongPassword = login(user.getDocument(), WRONG_PASSWORD);
        MvcResult unknownIdentifier = login("99977766655", PASSWORD);

        assertEquals(401, wrongPassword.getResponse().getStatus());
        assertEquals(401, unknownIdentifier.getResponse().getStatus());
        assertEquals("{\"error\":\"Invalid credentials\"}", wrongPassword.getResponse().getContentAsString());
        assertEquals(wrongPassword.getResponse().getContentAsString(),
                unknownIdentifier.getResponse().getContentAsString());
    }

    @Test
    void shouldRejectLoginWithoutDpopProof() throws Exception {
        User user = seedUser("66677788899", "login.noproof@example.com");

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(
                                Map.of("identifier", user.getDocument(), "password", PASSWORD))))
                .andReturn();

        assertEquals(401, login.getResponse().getStatus());
        assertEquals("{\"error\":\"Invalid DPoP proof\"}", login.getResponse().getContentAsString());
        assertEquals(0, countRows("devices", user));
    }

    @Test
    void shouldRejectLoginWithMultipleDpopHeaders() throws Exception {
        User user = seedUser("12312312312", "login.multiple@example.com");

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .header(DpopProofService.DPOP_HEADER,
                                device.proof("POST", "http://localhost/api/auth/login", null),
                                device.proof("POST", "http://localhost/api/auth/login", null))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(
                                Map.of("identifier", user.getDocument(), "password", PASSWORD))))
                .andReturn();

        assertEquals(401, login.getResponse().getStatus());
        assertEquals(0, countRows("devices", user));
    }

    @Test
    void shouldRejectReplayedDpopProof() throws Exception {
        User user = seedUser("77788899900", "login.replay@example.com");
        String proof = device.proof("POST", "http://localhost/api/auth/login", null);

        MvcResult first = login(user.getDocument(), PASSWORD, proof);
        MvcResult replay = login(user.getDocument(), PASSWORD, proof);

        assertEquals(200, first.getResponse().getStatus());
        assertEquals(401, replay.getResponse().getStatus());
        assertEquals("{\"error\":\"Invalid DPoP proof\"}", replay.getResponse().getContentAsString());
    }

    @Test
    void shouldBindIssuedTokenToDeviceOfProof() throws Exception {
        User user = seedUser("88899900011", "login.bind@example.com");

        MvcResult login = login(user.getDocument(), PASSWORD);

        String token = objectMapper.readTree(login.getResponse().getContentAsString()).get("token").asText();
        String boundJkt = jdbcTemplate.queryForObject(
                "SELECT d.jkt FROM access_tokens t JOIN devices d ON d.id = t.device_id WHERE t.token_hash = ?",
                String.class,
                hashToken(token));
        assertEquals(device.jkt(), boundJkt);
    }

    @Test
    void shouldReuseDeviceForSameKeyAndCreateAnotherForNewKey() throws Exception {
        User user = seedUser("99900011122", "login.devices@example.com");

        login(user.getDocument(), PASSWORD);
        login(user.getDocument(), PASSWORD);
        assertEquals(1, countRows("devices", user));
        assertEquals(2, countRows("access_tokens", user));

        DpopTestSupport otherDevice = new DpopTestSupport();
        login(user.getDocument(), PASSWORD, otherDevice.proof("POST", "http://localhost/api/auth/login", null));
        assertEquals(2, countRows("devices", user));
    }

    private int countRows(String table, User user) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE user_id = ?", Integer.class, user.getId());
    }

    private User seedUser(String document, String email) {
        User user = userRepository.saveAndFlush(
                new User(document, "Usuário de Teste", PASSWORD_HASH, email, null));
        createdUserIds.add(user.getId());
        return user;
    }

    private MvcResult login(String identifier, String password) throws Exception {
        return login(identifier, password, device.proof("POST", "http://localhost/api/auth/login", null));
    }

    private MvcResult login(String identifier, String password, String proof) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .header(DpopProofService.DPOP_HEADER, proof)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(
                                Map.of("identifier", identifier, "password", password))))
                .andReturn();

        if (result.getResponse().getStatus() == 200) {
            String token = objectMapper.readTree(result.getResponse().getContentAsString())
                    .get("token")
                    .asText();
            createdTokenHashes.add(hashToken(token));
        }
        return result;
    }

    private static String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
