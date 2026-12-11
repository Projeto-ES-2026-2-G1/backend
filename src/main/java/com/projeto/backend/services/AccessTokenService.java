package com.projeto.backend.services;

import com.projeto.backend.dto.AccessTokenIssueResponse;
import com.projeto.backend.exception.InvalidAccessTokenException;
import com.projeto.backend.model.AccessToken;
import com.projeto.backend.model.Device;
import com.projeto.backend.repository.AccessTokenRepository;
import com.projeto.backend.repository.DeviceRepository;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.security.AuthenticatedPrincipal;
import com.projeto.backend.security.DeviceBinding;
import jakarta.persistence.EntityNotFoundException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessTokenService {

    private static final Logger logger = LoggerFactory.getLogger(AccessTokenService.class);

    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AccessTokenRepository accessTokenRepository;
    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;
    private final Duration idleTimeout;

    public AccessTokenService(
            AccessTokenRepository accessTokenRepository,
            UserRepository userRepository,
            DeviceRepository deviceRepository,
            @Value("${access-token.idle-timeout:PT30M}") Duration idleTimeout) {
        if (idleTimeout.isZero() || idleTimeout.isNegative()) {
            throw new IllegalArgumentException("Access token idle timeout must be positive");
        }
        this.accessTokenRepository = accessTokenRepository;
        this.userRepository = userRepository;
        this.deviceRepository = deviceRepository;
        this.idleTimeout = idleTimeout;
    }

    @Transactional
    public AccessTokenIssueResponse issueToken(UUID userId, DeviceBinding binding) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found: " + userId);
        }
        deviceRepository.upsert(userId, binding.jkt(), binding.userAgent());
        Device device = deviceRepository.findByUser_IdAndJkt(userId, binding.jkt())
                .orElseThrow(() -> new IllegalStateException("Device not found after upsert"));

        String token = generateToken();
        AccessToken accessToken = new AccessToken(hashToken(token), device);
        accessTokenRepository.save(accessToken);

        return new AccessTokenIssueResponse(token, accessToken.getCreatedAt());
    }

    @Transactional
    public AuthenticatedPrincipal authenticate(String token, String jkt) {
        if (token == null || token.isBlank()) {
            throw new InvalidAccessTokenException();
        }

        AccessToken accessToken = accessTokenRepository.findByTokenHash(hashToken(token))
                .orElseThrow(InvalidAccessTokenException::new);

        Instant now = Instant.now();
        if (!accessToken.getLastRequestedAt().plus(idleTimeout).isAfter(now)) {
            throw new InvalidAccessTokenException();
        }

        Device device = accessToken.getDevice();
        if (!device.getJkt().equals(jkt)) {
            logger.warn("Access token presented with a key from another device");
            throw new InvalidAccessTokenException();
        }

        accessToken.setLastRequestedAt(now);
        device.markSeen(now);
        return new AuthenticatedPrincipal(accessToken.getUser().getId(), device.getId());
    }

    private String generateToken() {
        byte[] tokenBytes = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
