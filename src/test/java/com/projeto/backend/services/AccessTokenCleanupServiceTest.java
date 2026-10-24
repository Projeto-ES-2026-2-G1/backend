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

        service.cleanupExpiredTokens();

        Instant afterCleanup = Instant.now();
        ArgumentCaptor<Instant> cutoffCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(accessTokenRepository).deleteLastRequestedAtBefore(cutoffCaptor.capture());
        Instant cutoff = cutoffCaptor.getValue();
        Duration totalAge = retention.plus(idleTimeout);
        assertFalse(cutoff.isBefore(beforeCleanup.minus(totalAge)));
        assertFalse(cutoff.isAfter(afterCleanup.minus(totalAge)));
    }
}
