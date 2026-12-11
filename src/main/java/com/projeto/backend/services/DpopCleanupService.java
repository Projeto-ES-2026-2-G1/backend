package com.projeto.backend.services;

import com.projeto.backend.repository.DeviceRepository;
import com.projeto.backend.repository.DpopProofJtiRepository;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DpopCleanupService {

    private static final Logger logger = LoggerFactory.getLogger(DpopCleanupService.class);

    private final DpopProofJtiRepository jtiRepository;
    private final DeviceRepository deviceRepository;
    private final Duration deviceRetention;

    public DpopCleanupService(
            DpopProofJtiRepository jtiRepository,
            DeviceRepository deviceRepository,
            @Value("${device.retention:P30D}") Duration deviceRetention) {
        if (deviceRetention.isZero() || deviceRetention.isNegative()) {
            throw new IllegalArgumentException("Device retention must be positive");
        }
        this.jtiRepository = jtiRepository;
        this.deviceRepository = deviceRepository;
        this.deviceRetention = deviceRetention;
    }

    @Scheduled(fixedDelayString = "${dpop.jti-cleanup-interval:PT10M}")
    public void cleanupExpiredJtis() {
        int deletedCount = jtiRepository.deleteExpiredBefore(Instant.now());
        if (deletedCount > 0) {
            logger.info("Removed {} expired DPoP proof jtis", deletedCount);
        }
    }

    @Scheduled(fixedDelayString = "${device.cleanup-interval:PT24H}")
    @Transactional
    public void cleanupInactiveDevices() {
        Instant cutoff = Instant.now().minus(deviceRetention);
        int deletedCount = deviceRepository.deleteLastSeenAtBefore(cutoff);
        if (deletedCount > 0) {
            logger.info("Removed {} devices last seen before {}", deletedCount, cutoff);
        }
    }
}
