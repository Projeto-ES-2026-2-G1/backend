package com.projeto.backend.services;

import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.exception.InvalidAccessTokenException;
import com.projeto.backend.model.AccessToken;
import com.projeto.backend.model.Device;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.AccessTokenRepository;
import com.projeto.backend.repository.DeviceRepository;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.security.DeviceBinding;
import jakarta.persistence.EntityNotFoundException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessTokenServiceTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";
    private static final String JKT = "a".repeat(43);
    private static final DeviceBinding DEVICE = new DeviceBinding(JKT, "JUnit");

    @Mock
    private AccessTokenRepository accessTokenRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DeviceRepository deviceRepository;

    private AccessTokenService service;

    @BeforeEach
    void setUp() {
        service = new AccessTokenService(accessTokenRepository, userRepository, deviceRepository, Duration.ofMinutes(30));
    }

    @Test
    void shouldIssueTokenAndPersistOnlyItsHash() throws Exception {
        UUID userId = UUID.randomUUID();
        User user = new User("12345678901", "Adley Silva Mendes", PASSWORD_HASH, "adley@example.com", null);
        Device device = new Device(user, JKT, "JUnit");
        when(userRepository.existsById(userId)).thenReturn(true);
        when(deviceRepository.findByUser_IdAndJkt(userId, JKT)).thenReturn(Optional.of(device));
        when(accessTokenRepository.save(any(AccessToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AccessTokenIssueResponse response = service.issueToken(userId, DEVICE);

        byte[] tokenBytes = Base64.getUrlDecoder().decode(response.token());
        assertEquals(32, tokenBytes.length);
        assertTrue(response.token().matches("[A-Za-z0-9_-]{43}"));
        assertNotNull(response.createdAt());

        ArgumentCaptor<AccessToken> tokenCaptor = ArgumentCaptor.forClass(AccessToken.class);
        verify(accessTokenRepository).save(tokenCaptor.capture());
        AccessToken savedToken = tokenCaptor.getValue();
        String expectedHash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(response.token().getBytes(StandardCharsets.UTF_8)));
        assertEquals(expectedHash, savedToken.getTokenHash());
        assertNotEquals(response.token(), savedToken.getTokenHash());
        assertEquals(user, savedToken.getUser());
        assertEquals(device, savedToken.getDevice());
        verify(deviceRepository).upsert(userId, JKT, "JUnit");
        assertEquals(response.createdAt(), savedToken.getCreatedAt());
    }

    @Test
    void shouldRejectIssuanceForUnknownUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> service.issueToken(userId, DEVICE));

        verify(deviceRepository, never()).upsert(any(), any(), any());
        verify(accessTokenRepository, never()).save(any(AccessToken.class));
    }

    @Test
    void shouldRetrieveUserIdAndRefreshLastRequestTime() throws Exception {
        String token = "token-value";
        UUID userId = UUID.randomUUID();
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        AccessToken accessToken = new AccessToken(hashToken(token), new Device(user, JKT, null));
        Instant previousRequest = Instant.now().minus(Duration.ofMinutes(5));
        accessToken.setLastRequestedAt(previousRequest);
        when(accessTokenRepository.findByTokenHash(hashToken(token))).thenReturn(Optional.of(accessToken));

        UUID retrievedUserId = service.retrieveUserId(token);

        assertEquals(userId, retrievedUserId);
        assertTrue(accessToken.getLastRequestedAt().isAfter(previousRequest));
        verify(accessTokenRepository).findByTokenHash(hashToken(token));
    }

    @Test
    void shouldRejectUnknownToken() throws Exception {
        String token = "unknown-token";
        when(accessTokenRepository.findByTokenHash(hashToken(token))).thenReturn(Optional.empty());

        assertThrows(InvalidAccessTokenException.class, () -> service.retrieveUserId(token));
    }

    @Test
    void shouldRejectExpiredToken() throws Exception {
        String token = "expired-token";
        User user = new User("12345678901", "Maria Silva", PASSWORD_HASH, "maria@example.com", null);
        AccessToken accessToken = new AccessToken(hashToken(token), new Device(user, JKT, null));
        Instant expiredRequest = Instant.now().minus(Duration.ofMinutes(31));
        accessToken.setLastRequestedAt(expiredRequest);
        when(accessTokenRepository.findByTokenHash(hashToken(token))).thenReturn(Optional.of(accessToken));

        assertThrows(InvalidAccessTokenException.class, () -> service.retrieveUserId(token));
        assertEquals(expiredRequest, accessToken.getLastRequestedAt());
    }

    @Test
    void shouldRejectBlankToken() {
        assertThrows(InvalidAccessTokenException.class, () -> service.retrieveUserId(" "));
    }

    private static String hashToken(String token) throws Exception {
        return HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
    }
}
