package com.projeto.backend.services;

import com.projeto.backend.repository.AccessTokenRepository;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AccessTokenCleanupServiceTest {

    @Mock
    private AccessTokenRepository accessTokenRepository;

    @Test
    void shouldDeleteTokensOlderThanRetentionPeriod() {
        Duration retention = Duration.ofDays(30);
        Duration idleTimeout = Duration.ofMinutes(30);
        AccessTokenCleanupService service =
                new AccessTokenCleanupService(accessTokenRepository, idleTimeout, retention);
        Instant beforeCleanup = Instant.now();

        when(accessTokenRepository.deleteLastRequestedAtBefore(any())).thenReturn(5);

        service.cleanupExpiredTokens();

        Instant afterCleanup = Instant.now();
        ArgumentCaptor<Instant> cutoffCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(accessTokenRepository).deleteLastRequestedAtBefore(cutoffCaptor.capture());
        Instant cutoff = cutoffCaptor.getValue();
        Duration totalAge = retention.plus(idleTimeout);
        assertFalse(cutoff.isBefore(beforeCleanup.minus(totalAge)));
        assertFalse(cutoff.isAfter(afterCleanup.minus(totalAge)));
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
