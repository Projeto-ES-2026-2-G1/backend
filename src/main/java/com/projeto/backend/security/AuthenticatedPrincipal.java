package com.projeto.backend.security;

import java.util.UUID;

public record AuthenticatedPrincipal(UUID userId, UUID deviceId) {

    public static final String REQUEST_ATTRIBUTE = "com.projeto.backend.security.AuthenticatedPrincipal";
}
