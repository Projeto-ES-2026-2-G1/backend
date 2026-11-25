package com.projeto.backend.security;

import java.time.Instant;

public record VerifiedDpopProof(String jkt, String jti, Instant expiresAt) {
}
