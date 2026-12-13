package com.projeto.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.repository.AccessTokenRepository;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.security.DpopTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserRegistrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccessTokenRepository accessTokenRepository;

    private final DpopTestSupport device = new DpopTestSupport();

    @BeforeEach
    void cleanDatabase() {
        accessTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldRegisterUserAndRedeemByIdAndToken() throws Exception {
        String registerPayload = """
                {
                  "document": "12345678901",
                  "name": "Joao Silva",
                  "password": "password123",
                  "email": "joao@example.com",
                  "phone": "83988887777"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .with(device.proof())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.userId").isNotEmpty())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        String userId = json.get("userId").asText();
        String token = json.get("token").asText();

        mockMvc.perform(get("/api/auth/users/{userId}", userId).with(device.authorization(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.document").value("12345678901"))
                .andExpect(jsonPath("$.name").value("Joao Silva"))
                .andExpect(jsonPath("$.email").value("joao@example.com"))
                .andExpect(jsonPath("$.phone").value("83988887777"))
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(get("/api/auth/me").with(device.authorization(token)))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.email").value("joao@example.com"));
    }

    @Test
    void shouldReturnConflictWhenDocumentOrEmailAlreadyRegistered() throws Exception {
        String payload = """
                {
                  "document": "12345678901",
                  "name": "Joao Silva",
                  "password": "password123",
                  "email": "joao@example.com",
                  "phone": "83988887777"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .with(device.proof())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .with(device.proof())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void shouldRejectRegistrationWithoutDpopProofAndNotCreateUser() throws Exception {
        String payload = """
                {
                  "document": "12345678901",
                  "name": "Joao Silva",
                  "password": "password123",
                  "email": "joao@example.com"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid DPoP proof"));

        assertTrue(userRepository.findByDocument("12345678901").isEmpty());
    }

    @Test
    void shouldReturnBadRequestWhenRegistrationPayloadIsInvalid() throws Exception {
        String invalidPayload = """
                {
                  "document": "123",
                  "name": "",
                  "password": "123",
                  "email": "invalido"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .with(device.proof())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("document"),
                        org.hamcrest.Matchers.containsString("name"),
                        org.hamcrest.Matchers.containsString("password"),
                        org.hamcrest.Matchers.containsString("email"))));
    }

    @Test
    void shouldRegisterMultipleUsersWithoutDocument() throws Exception {
        String omittedPayload = """
                {
                  "name": "Usuario Sem Campo",
                  "password": "password123",
                  "email": "semcampo@example.com"
                }
                """;
        String nullPayload = """
                {
                  "document": null,
                  "name": "Usuario Doc Null",
                  "password": "password123",
                  "email": "docnull@example.com"
                }
                """;
        String blankPayload = """
                {
                  "document": "   ",
                  "name": "Usuario Doc Vazio",
                  "password": "password123",
                  "email": "docvazio@example.com"
                }
                """;

        MvcResult firstResult = mockMvc.perform(post("/api/auth/register")
                        .with(device.proof())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(omittedPayload))
                .andExpect(status().isCreated())
                .andReturn();

        mockMvc.perform(post("/api/auth/register")
                        .with(device.proof())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nullPayload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .with(device.proof())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blankPayload))
                .andExpect(status().isCreated());

        String token = objectMapper.readTree(firstResult.getResponse().getContentAsString())
                .get("token")
                .asText();

        mockMvc.perform(get("/api/auth/me").with(device.authorization(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("semcampo@example.com"))
                .andExpect(jsonPath("$.document").value(org.hamcrest.Matchers.nullValue()));
    }
}