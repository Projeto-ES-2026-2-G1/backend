package com.projeto.backend.security;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.BankAccountRepository;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.services.AccessTokenService;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserPathOwnershipIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private BankAccountRepository bankAccounts;

    @Autowired
    private AccessTokenService accessTokenService;

    private final DpopTestSupport device = new DpopTestSupport();
    private User caller;
    private User otherUser;
    private RequestPostProcessor callerAuthorization;

    @BeforeEach
    void setUp() {
        caller = createUser();
        otherUser = createUser();
        String token = accessTokenService.issueToken(caller.getId(), device.binding()).token();
        callerAuthorization = device.authorization(token);
    }

    @AfterEach
    void cleanUp() {
        users.deleteAllById(List.of(caller.getId(), otherUser.getId()));
    }

    @Test
    void shouldAllowRoutesOfAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/users/{userId}/bank-accounts", caller.getId()).with(callerAuthorization))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/auth/users/{userId}", caller.getId()).with(callerAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(caller.getId().toString()));
    }

    @Test
    void shouldAcceptUppercaseUserIdOfAuthenticatedUser() throws Exception {
        String uppercaseId = caller.getId().toString().toUpperCase();

        mockMvc.perform(get("/api/users/{userId}/bank-accounts", uppercaseId).with(callerAuthorization))
                .andExpect(status().isOk());
    }

    @Test
    void shouldHideReadingAnotherUsersData() throws Exception {
        expectNotFound(mockMvc.perform(
                get("/api/users/{userId}/bank-accounts", otherUser.getId()).with(callerAuthorization)));
        expectNotFound(mockMvc.perform(
                get("/api/users/{userId}/categories", otherUser.getId()).with(callerAuthorization)));
        expectNotFound(mockMvc.perform(
                get("/api/auth/users/{userId}", otherUser.getId()).with(callerAuthorization)));
    }

    @Test
    void shouldHideWritingAnotherUsersDataWithoutSideEffects() throws Exception {
        expectNotFound(mockMvc.perform(post("/api/users/{userId}/bank-accounts", otherUser.getId())
                .with(callerAuthorization)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "name": "Conta indevida",
                          "initialBalance": 10.0,
                          "context": "PERSONAL"
                        }
                        """)));

        assertTrue(bankAccounts.findAllByUser_Id(otherUser.getId()).isEmpty());
    }

    @Test
    void shouldHideMalformedUserId() throws Exception {
        expectNotFound(mockMvc.perform(
                get("/api/users/{userId}/bank-accounts", "not-a-uuid").with(callerAuthorization)));
    }

    private User createUser() {
        return users.saveAndFlush(new User(
                String.format("%011d", ThreadLocalRandom.current().nextLong(100_000_000_000L)),
                "Usuário de Rota",
                PASSWORD_HASH,
                UUID.randomUUID() + "@example.com",
                null));
    }

    private static void expectNotFound(ResultActions result) throws Exception {
        result.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));
    }
}
