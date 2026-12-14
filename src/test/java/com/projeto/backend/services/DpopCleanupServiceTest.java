package com.projeto.backend.services;

import com.projeto.backend.repository.DeviceRepository;
import com.projeto.backend.repository.DpopProofJtiRepository;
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
class DpopCleanupServiceTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-10-15T12:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);

    @Mock
    private DpopProofJtiRepository jtiRepository;

    @Mock
    private DeviceRepository deviceRepository;

    @Test
    void shouldDeleteJtisExpiredUntilNowWhenCountGreaterThanZero() {
        DpopCleanupService service =
                new DpopCleanupService(jtiRepository, deviceRepository, Duration.ofDays(30), FIXED_CLOCK);
        when(jtiRepository.deleteExpiredBefore(any())).thenReturn(3);

        service.cleanupExpiredJtis();

        ArgumentCaptor<Instant> cutoff = ArgumentCaptor.forClass(Instant.class);
        verify(jtiRepository).deleteExpiredBefore(cutoff.capture());
        assertEquals(FIXED_NOW, cutoff.getValue());
    }

    @Test
    void shouldDeleteJtisExpiredUntilNowWhenCountIsZero() {
        DpopCleanupService service = new DpopCleanupService(jtiRepository, deviceRepository, Duration.ofDays(30));
        when(jtiRepository.deleteExpiredBefore(any())).thenReturn(0);

        service.cleanupExpiredJtis();

        verify(jtiRepository).deleteExpiredBefore(any());
    }

    @Test
    void shouldDeleteDevicesNotSeenWithinRetentionWhenCountGreaterThanZero() {
        DpopCleanupService service =
                new DpopCleanupService(jtiRepository, deviceRepository, Duration.ofDays(30), FIXED_CLOCK);
        when(deviceRepository.deleteLastSeenAtBefore(any())).thenReturn(2);

        service.cleanupInactiveDevices();

        ArgumentCaptor<Instant> cutoff = ArgumentCaptor.forClass(Instant.class);
        verify(deviceRepository).deleteLastSeenAtBefore(cutoff.capture());
        assertEquals(FIXED_NOW.minus(Duration.ofDays(30)), cutoff.getValue());
    }

    @Test
    void shouldDeleteDevicesNotSeenWithinRetentionWhenCountIsZero() {
        DpopCleanupService service =
                new DpopCleanupService(jtiRepository, deviceRepository, Duration.ofDays(30), FIXED_CLOCK);
        when(deviceRepository.deleteLastSeenAtBefore(any())).thenReturn(0);

        service.cleanupInactiveDevices();

        verify(deviceRepository).deleteLastSeenAtBefore(FIXED_NOW.minus(Duration.ofDays(30)));
    }

    @Test
    void shouldRejectNonPositiveRetention() {
        assertThrows(IllegalArgumentException.class,
                () -> new DpopCleanupService(jtiRepository, deviceRepository, Duration.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new DpopCleanupService(jtiRepository, deviceRepository, Duration.ofDays(-1)));
    }
}
