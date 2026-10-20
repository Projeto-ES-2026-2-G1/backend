package com.projeto.backend.services;

import com.projeto.backend.repository.AccessTokenRepository;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessTokenCleanupService {

    private static final Logger logger = LoggerFactory.getLogger(AccessTokenCleanupService.class);

    private final AccessTokenRepository accessTokenRepository;
    private final Duration idleTimeout;
    private final Duration retention;

    public AccessTokenCleanupService(
            AccessTokenRepository accessTokenRepository,
            @Value("${access-token.idle-timeout:PT30M}") Duration idleTimeout,
            @Value("${access-token.retention:P30D}") Duration retention) {
        if (idleTimeout.isZero() || idleTimeout.isNegative()) {
            throw new IllegalArgumentException("Access token idle timeout must be positive");
        }
        if (retention.isZero() || retention.isNegative()) {
            throw new IllegalArgumentException("Access token retention must be positive");
        }
        this.accessTokenRepository = accessTokenRepository;
        this.idleTimeout = idleTimeout;
        this.retention = retention;
    }

    @Scheduled(fixedDelayString = "${access-token.cleanup-interval:PT24H}")
    @Transactional
    public void cleanupExpiredTokens() {
        Instant cutoff = Instant.now().minus(idleTimeout).minus(retention);
        int deletedCount = accessTokenRepository.deleteLastRequestedAtBefore(cutoff);
        if (deletedCount > 0) {
            logger.info("Removed {} access tokens last requested before {}", deletedCount, cutoff);
        }
    }
}
