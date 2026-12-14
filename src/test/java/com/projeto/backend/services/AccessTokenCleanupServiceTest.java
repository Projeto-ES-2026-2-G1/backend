package com.projeto.backend.services;

import com.projeto.backend.repository.AccessTokenRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessTokenCleanupServiceTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-10-15T12:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

    @Mock
    private AccessTokenRepository accessTokenRepository;

    @Test
    void shouldDeleteTokensOlderThanRetentionPeriod() {
        Duration retention = Duration.ofDays(30);
        Duration idleTimeout = Duration.ofMinutes(30);
        AccessTokenCleanupService service =
                new AccessTokenCleanupService(accessTokenRepository, idleTimeout, retention, FIXED_CLOCK);

        when(accessTokenRepository.deleteLastRequestedAtBefore(any())).thenReturn(5);

        service.cleanupExpiredTokens();

        ArgumentCaptor<Instant> cutoffCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(accessTokenRepository).deleteLastRequestedAtBefore(cutoffCaptor.capture());
        assertEquals(FIXED_NOW.minus(idleTimeout).minus(retention), cutoffCaptor.getValue());
    }

    @Test
    void shouldNotLogWhenDeletedCountIsZero() {
        AccessTokenCleanupService service =
                new AccessTokenCleanupService(accessTokenRepository, Duration.ofMinutes(30), Duration.ofDays(30));
        when(accessTokenRepository.deleteLastRequestedAtBefore(any())).thenReturn(0);

        service.cleanupExpiredTokens();

        verify(accessTokenRepository).deleteLastRequestedAtBefore(any());
    }

    @Test
    void shouldRejectNonPositiveIdleTimeout() {
        assertThrows(IllegalArgumentException.class,
                () -> new AccessTokenCleanupService(accessTokenRepository, Duration.ZERO, Duration.ofDays(30)));
        assertThrows(IllegalArgumentException.class,
                () -> new AccessTokenCleanupService(
                        accessTokenRepository, Duration.ofMinutes(-1), Duration.ofDays(30)));
    }

    @Test
    void shouldRejectNonPositiveRetention() {
        assertThrows(IllegalArgumentException.class,
                () -> new AccessTokenCleanupService(accessTokenRepository, Duration.ofMinutes(30), Duration.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new AccessTokenCleanupService(
                        accessTokenRepository, Duration.ofMinutes(30), Duration.ofDays(-1)));
    }
}
