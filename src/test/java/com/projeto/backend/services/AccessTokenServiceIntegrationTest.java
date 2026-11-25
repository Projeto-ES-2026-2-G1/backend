package com.projeto.backend.services;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.model.AccessToken;
import com.projeto.backend.model.Device;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.AccessTokenRepository;
import com.projeto.backend.repository.DeviceRepository;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.security.DeviceBinding;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({AccessTokenService.class, AccessTokenCleanupService.class})
class AccessTokenServiceIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";
    private static final String JKT = "a".repeat(43);
    private static final DeviceBinding DEVICE = new DeviceBinding(JKT, "JUnit");

    @Autowired
    private AccessTokenService accessTokenService;

    @Autowired
    private AccessTokenCleanupService accessTokenCleanupService;

    @Autowired
    private AccessTokenRepository accessTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldPersistIssuedTokenHashForUser() throws Exception {
        User user = userRepository.saveAndFlush(
                new User("12345678901", "Adley Silva Mendes", PASSWORD_HASH, "adley@example.com", null));

        AccessTokenIssueResponse issued = accessTokenService.issueToken(user.getId(), DEVICE);
        accessTokenRepository.flush();

        String expectedHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(issued.token().getBytes(StandardCharsets.UTF_8)));
        AccessToken stored = accessTokenRepository.findByTokenHash(expectedHash).orElseThrow();
        assertEquals(user.getId(), stored.getUser().getId());
        assertEquals(JKT, stored.getDevice().getJkt());
        assertNotNull(issued.createdAt());
    }

    @Test
    void shouldReuseDeviceForSameKeyAndRefreshUserAgent() {
        User user = userRepository.saveAndFlush(
                new User("12345678905", "Device Reuse User", PASSWORD_HASH, "reuse@example.com", null));

        accessTokenService.issueToken(user.getId(), new DeviceBinding(JKT, "Firefox 140"));
        accessTokenService.issueToken(user.getId(), new DeviceBinding(JKT, "Firefox 141"));
        accessTokenService.issueToken(user.getId(), new DeviceBinding("b".repeat(43), "Android"));
        accessTokenRepository.flush();

        assertEquals(2, countRows("devices", user));
        assertEquals(3, countRows("access_tokens", user));
        Device reused = deviceRepository.findByUser_IdAndJkt(user.getId(), JKT).orElseThrow();
        assertEquals("Firefox 141", reused.getUserAgent());
    }

    @Test
    void shouldTruncateLongUserAgentOnUpsert() {
        User user = userRepository.saveAndFlush(
                new User("12345678906", "Long Agent User", PASSWORD_HASH, "agent@example.com", null));

        accessTokenService.issueToken(user.getId(), new DeviceBinding(JKT, "x".repeat(400)));

        Device device = deviceRepository.findByUser_IdAndJkt(user.getId(), JKT).orElseThrow();
        assertEquals(255, device.getUserAgent().length());
    }

    @Test
    void shouldAuthenticateAndPersistLastRequestTime() throws Exception {
        User user = userRepository.saveAndFlush(
                new User("12345678902", "João Souza", PASSWORD_HASH, "joao@example.com", null));
        AccessTokenIssueResponse issued = accessTokenService.issueToken(user.getId(), DEVICE);
        String tokenHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(issued.token().getBytes(StandardCharsets.UTF_8)));
        AccessToken stored = accessTokenRepository.findByTokenHash(tokenHash).orElseThrow();
        Instant oldRequest = Instant.now().minus(Duration.ofMinutes(5));
        stored.setLastRequestedAt(oldRequest);
        accessTokenRepository.flush();

        var principal = accessTokenService.authenticate(issued.token(), JKT);
        accessTokenRepository.flush();

        AccessToken refreshed = accessTokenRepository.findByTokenHash(tokenHash).orElseThrow();
        assertEquals(user.getId(), principal.userId());
        assertEquals(stored.getDevice().getId(), principal.deviceId());
        assertTrue(refreshed.getLastRequestedAt().isAfter(oldRequest));
    }

    @Test
    void shouldDeleteTokensPastRetentionPeriodAndKeepRecentTokens() {
        User oldTokenUser = userRepository.saveAndFlush(
                new User("12345678903", "Old Token User", PASSWORD_HASH, "old@example.com", null));
        User recentTokenUser = userRepository.saveAndFlush(
                new User("12345678904", "Recent Token User", PASSWORD_HASH, "recent@example.com", null));
        AccessToken oldToken = new AccessToken("a".repeat(64), deviceOf(oldTokenUser));
        oldToken.setLastRequestedAt(Instant.now().minus(Duration.ofDays(31)));
        AccessToken recentToken = new AccessToken("b".repeat(64), deviceOf(recentTokenUser));
        recentToken.setLastRequestedAt(Instant.now().minus(Duration.ofDays(29)));
        accessTokenRepository.saveAllAndFlush(List.of(oldToken, recentToken));

        accessTokenCleanupService.cleanupExpiredTokens();

        assertTrue(accessTokenRepository.findByTokenHash(oldToken.getTokenHash()).isEmpty());
        assertTrue(accessTokenRepository.findByTokenHash(recentToken.getTokenHash()).isPresent());
    }

    private int countRows(String table, User user) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE user_id = ?", Integer.class, user.getId());
    }

    private Device deviceOf(User user) {
        return deviceRepository.saveAndFlush(new Device(user, JKT, null));
    }
}
