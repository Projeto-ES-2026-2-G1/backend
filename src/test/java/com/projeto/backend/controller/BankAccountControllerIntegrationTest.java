package com.projeto.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.BankAccount;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.security.DpopTestSupport;
import com.projeto.backend.services.AccessTokenService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BankAccountControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private AccessTokenService accessTokenService;

    private final DpopTestSupport device = new DpopTestSupport();

    @Autowired
    private BankAccountRepository bankAccounts;

    @Autowired
    private ObjectMapper objectMapper;

    private RequestPostProcessor authenticatedAs(User user) {
        return device.authorization(accessTokenService.issueToken(user.getId(), device.binding()).token());
    }

    private User createUser() {
        String document = String.format(
                "%011d",
                ThreadLocalRandom.current().nextLong(100_000_000_000L));
        return users.saveAndFlush(new User(
                document,
                "Maria Silva",
                PASSWORD_HASH,
                UUID.randomUUID() + "@example.com",
                null));
    }

    @Test
    void shouldCreateListUpdateGetAndDeleteBankAccount() throws Exception {
        User user = createUser();
        String baseUrl = "/api/users/" + user.getId() + "/bank-accounts";
        String createRequest = requestBody("Main account", 125.5, "PERSONAL");

        String response = mockMvc.perform(post(baseUrl)
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Main account"))
                .andExpect(jsonPath("$.financialInstitution").value("Bank"))
                .andExpect(jsonPath("$.initialBalance").value(125.5))
                .andExpect(jsonPath("$.currentBalance").value(125.5))
                .andExpect(jsonPath("$.context").value("PERSONAL"))
                .andExpect(jsonPath("$.userId").value(user.getId().toString()))
                .andExpect(jsonPath("$.initialBalanceUpdatedAt").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();
        UUID bankAccountId = UUID.fromString(objectMapper.readTree(response).get("id").asText());

        BankAccount saved = bankAccounts.findByIdAndUser_Id(bankAccountId, user.getId()).orElseThrow();
        assertEquals(BigDecimal.valueOf(125.5), saved.getInitialBalance());
        assertEquals(BigDecimal.valueOf(125.5), saved.getCurrentBalance());
        assertEquals(Context.PERSONAL, saved.getContext());

        mockMvc.perform(get(baseUrl).with(authenticatedAs(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(bankAccountId.toString()));

        String beforeUpdate = mockMvc.perform(get(baseUrl + "/" + bankAccountId).with(authenticatedAs(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bankAccountId.toString()))
                .andReturn()
                .getResponse()
                .getContentAsString();
        Instant initialTimestamp = Instant.parse(
                objectMapper.readTree(beforeUpdate).get("initialBalanceUpdatedAt").asText());

        String updateResponse = mockMvc.perform(put(baseUrl + "/" + bankAccountId)
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody("Updated account", 200.0, "COMPANY")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated account"))
                .andExpect(jsonPath("$.initialBalance").value(200.0))
                .andExpect(jsonPath("$.currentBalance").value(200.0))
                .andExpect(jsonPath("$.context").value("COMPANY"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        Instant updatedTimestamp = Instant.parse(
                objectMapper.readTree(updateResponse).get("initialBalanceUpdatedAt").asText());
        assertTrue(updatedTimestamp.isAfter(initialTimestamp));

        BankAccount updated = bankAccounts.findByIdAndUser_Id(bankAccountId, user.getId()).orElseThrow();
        assertEquals("Updated account", updated.getName());
        assertEquals(BigDecimal.valueOf(200.0), updated.getInitialBalance());
        assertEquals(BigDecimal.valueOf(200.0), updated.getCurrentBalance());
        assertEquals(Context.COMPANY, updated.getContext());

        mockMvc.perform(delete(baseUrl + "/" + bankAccountId).with(authenticatedAs(user)))
                .andExpect(status().isNoContent());

        assertFalse(bankAccounts.existsById(bankAccountId));
    }

    @Test
    void shouldPreserveInitialBalanceTimestampWhenBalanceIsUnchanged() throws Exception {
        User user = createUser();
        String baseUrl = "/api/users/" + user.getId() + "/bank-accounts";
        String createResponse = mockMvc.perform(post(baseUrl)
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody("Main account", 125.5, "PERSONAL")))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        UUID bankAccountId = UUID.fromString(objectMapper.readTree(createResponse).get("id").asText());
        String persistedResponse = mockMvc.perform(get(baseUrl + "/" + bankAccountId).with(authenticatedAs(user)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode persistedJson = objectMapper.readTree(persistedResponse);
        String timestamp = persistedJson.get("initialBalanceUpdatedAt").asText();

        mockMvc.perform(put(baseUrl + "/" + bankAccountId)
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody("Other name", 125.5, "COMPANY")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.initialBalanceUpdatedAt").value(timestamp));
    }

    @Test
    void shouldNotExposeOrModifyAccountOwnedByAnotherUser() throws Exception {
        User owner = createUser();
        User otherUser = createUser();
        BankAccount account = bankAccounts.saveAndFlush(new BankAccount(
                "Owner's account",
                "Bank",
                BigDecimal.valueOf(75.0),
                Context.PERSONAL,
                owner));
        String otherUserUrl = "/api/users/" + otherUser.getId() + "/bank-accounts/" + account.getId();

        mockMvc.perform(get(otherUserUrl).with(authenticatedAs(otherUser)))
                .andExpect(status().isNotFound());

        mockMvc.perform(put(otherUserUrl)
                        .with(authenticatedAs(otherUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody("Unauthorized account update", 300.0, "COMPANY")))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete(otherUserUrl).with(authenticatedAs(otherUser)))
                .andExpect(status().isNotFound());

        BankAccount unchanged = bankAccounts.findById(account.getId()).orElseThrow();
        assertEquals("Owner's account", unchanged.getName());
        assertEquals(BigDecimal.valueOf(75.0), unchanged.getInitialBalance());
        assertEquals(BigDecimal.valueOf(75.0), unchanged.getCurrentBalance());
        assertEquals(Context.PERSONAL, unchanged.getContext());
        assertTrue(bankAccounts.existsById(account.getId()));
    }

    @Test
    void shouldHidePathOfAnotherUser() throws Exception {
        User caller = createUser();
        UUID userId = UUID.randomUUID();

        mockMvc.perform(post("/api/users/{userId}/bank-accounts", userId)
                        .with(authenticatedAs(caller))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody("Account", 10.0, "PERSONAL")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));

        mockMvc.perform(get("/api/users/{userId}/bank-accounts", userId).with(authenticatedAs(caller)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));
    }

    private String requestBody(String name, double initialBalance, String context) {
        return """
                {%n\
                  "name": "%s",%n\
                  "financialInstitution": "Bank",%n\
                  "initialBalance": %s,%n\
                  "context": "%s"%n\
                }%n\
                """.formatted(name, initialBalance, context);
    }
}
