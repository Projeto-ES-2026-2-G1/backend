package com.projeto.backend.services;

import com.projeto.backend.repository.DeviceRepository;
import com.projeto.backend.repository.DpopProofJtiRepository;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DpopCleanupServiceTest {

    @Mock
    private DpopProofJtiRepository jtiRepository;

    @Mock
    private DeviceRepository deviceRepository;

    @Test
    void shouldDeleteJtisExpiredUntilNow() {
        DpopCleanupService service = new DpopCleanupService(jtiRepository, deviceRepository, Duration.ofDays(30));
        Instant before = Instant.now();

        service.cleanupExpiredJtis();

        ArgumentCaptor<Instant> cutoff = ArgumentCaptor.forClass(Instant.class);
        verify(jtiRepository).deleteExpiredBefore(cutoff.capture());
        assertFalse(cutoff.getValue().isBefore(before));
        assertFalse(cutoff.getValue().isAfter(Instant.now()));
    }

    @Test
    void shouldDeleteDevicesNotSeenWithinRetention() {
        DpopCleanupService service = new DpopCleanupService(jtiRepository, deviceRepository, Duration.ofDays(30));
        Instant expectedCutoff = Instant.now().minus(Duration.ofDays(30));

        service.cleanupInactiveDevices();

        ArgumentCaptor<Instant> cutoff = ArgumentCaptor.forClass(Instant.class);
        verify(deviceRepository).deleteLastSeenAtBefore(cutoff.capture());
        assertTrue(Duration.between(expectedCutoff, cutoff.getValue()).abs().toSeconds() < 5);
    }

    @Test
    void shouldRejectNonPositiveRetention() {
        assertThrows(IllegalArgumentException.class,
                () -> new DpopCleanupService(jtiRepository, deviceRepository, Duration.ZERO));
    }
}
