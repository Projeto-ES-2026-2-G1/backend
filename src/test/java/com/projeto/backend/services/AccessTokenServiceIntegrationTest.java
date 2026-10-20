package com.projeto.backend.services;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.model.AccessToken;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.AccessTokenRepository;
import com.projeto.backend.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(AccessTokenService.class)
class AccessTokenServiceIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";

    @Autowired
    private AccessTokenService accessTokenService;

    @Autowired
    private AccessTokenRepository accessTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldPersistIssuedTokenHashForUser() throws Exception {
        User user = userRepository.saveAndFlush(
                new User("12345678901", "Adley Silva Mendes", PASSWORD_HASH, "adley@example.com", null));

        AccessTokenIssueResponse issued = accessTokenService.issueToken(user.getId());
        accessTokenRepository.flush();

        AccessToken stored = accessTokenRepository.findAll().getFirst();
        String expectedHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(issued.token().getBytes(StandardCharsets.UTF_8)));
        assertEquals(expectedHash, stored.getTokenHash());
        assertEquals(user.getId(), stored.getUser().getId());
        assertNotNull(issued.createdAt());
    }

    @Test
    void shouldRetrieveUserIdAndPersistLastRequestTime() throws Exception {
        User user = userRepository.saveAndFlush(
                new User("12345678902", "João Souza", PASSWORD_HASH, "joao@example.com", null));
        AccessTokenIssueResponse issued = accessTokenService.issueToken(user.getId());
        String tokenHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(issued.token().getBytes(StandardCharsets.UTF_8)));
        AccessToken stored = accessTokenRepository.findByTokenHash(tokenHash).orElseThrow();
        Instant oldRequest = Instant.now().minus(Duration.ofMinutes(5));
        stored.setLastRequestedAt(oldRequest);
        accessTokenRepository.flush();

        var retrievedUserId = accessTokenService.retrieveUserId(issued.token());
        accessTokenRepository.flush();

        AccessToken refreshed = accessTokenRepository.findByTokenHash(tokenHash).orElseThrow();
        assertEquals(user.getId(), retrievedUserId);
        assertTrue(refreshed.getLastRequestedAt().isAfter(oldRequest));
    }
}
