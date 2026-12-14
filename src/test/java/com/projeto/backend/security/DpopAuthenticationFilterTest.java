package com.projeto.backend.security;

import com.projeto.backend.exception.InvalidAccessTokenException;
import com.projeto.backend.exception.InvalidDpopProofException;
import com.projeto.backend.services.AccessTokenService;
import jakarta.servlet.FilterChain;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DpopAuthenticationFilterTest {

    @Mock
    private DpopProofService dpopProofService;

    @Mock
    private AccessTokenService accessTokenService;

    @InjectMocks
    private DpopAuthenticationFilter filter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = org.mockito.Mockito.mock(FilterChain.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "Bearer token-value",
            "Basic credentials",
            "DPOP token-value",
            "DPoP",
            "DPoP   "
    })
    void shouldRejectMissingOrInvalidAuthorizationHeader(String authHeader) throws Exception {
        if (authHeader != null) {
            request.addHeader(HttpHeaders.AUTHORIZATION, authHeader);
        }
        request.setRequestURI("/api/users/123/bank-accounts");

        if ("DPOP token-value".equals(authHeader)) {
            when(dpopProofService.validate(eq(request), eq("token-value")))
                    .thenThrow(new InvalidDpopProofException("missing proof"));
        }

        filter.doFilter(request, response, filterChain);

        org.junit.jupiter.api.Assertions.assertEquals(401, response.getStatus());
    }

    @Test
    void shouldProceedWhenValidTokenAndProof() throws Exception {
        String token = "valid-access-token";
        request.addHeader(HttpHeaders.AUTHORIZATION, "DPoP " + token);
        request.setRequestURI("/api/users/123/bank-accounts");

        VerifiedDpopProof proof = new VerifiedDpopProof("jkt123", "jti123", java.time.Instant.now().plusSeconds(60));
        AuthenticatedPrincipal principal = new AuthenticatedPrincipal(UUID.randomUUID(), UUID.randomUUID());

        when(dpopProofService.validate(eq(request), eq(token))).thenReturn(proof);
        when(accessTokenService.authenticate(eq(token), eq("jkt123"))).thenReturn(principal);

        filter.doFilter(request, response, filterChain);

        org.junit.jupiter.api.Assertions.assertEquals(200, response.getStatus());
        verify(filterChain).doFilter(request, response);
        org.junit.jupiter.api.Assertions.assertEquals(
                principal, request.getAttribute(AuthenticatedPrincipal.REQUEST_ATTRIBUTE));
    }

    @Test
    void shouldRejectWhenDpopProofInvalid() throws Exception {
        String token = "valid-access-token";
        request.addHeader(HttpHeaders.AUTHORIZATION, "DPoP " + token);
        request.setRequestURI("/api/users/123/bank-accounts");

        when(dpopProofService.validate(eq(request), eq(token)))
                .thenThrow(new InvalidDpopProofException("invalid signature"));

        filter.doFilter(request, response, filterChain);

        org.junit.jupiter.api.Assertions.assertEquals(401, response.getStatus());
    }

    @Test
    void shouldRejectWhenAccessTokenInvalid() throws Exception {
        String token = "invalid-access-token";
        request.addHeader(HttpHeaders.AUTHORIZATION, "DPoP " + token);
        request.setRequestURI("/api/users/123/bank-accounts");

        VerifiedDpopProof proof = new VerifiedDpopProof("jkt123", "jti123", java.time.Instant.now().plusSeconds(60));
        when(dpopProofService.validate(eq(request), eq(token))).thenReturn(proof);
        when(accessTokenService.authenticate(eq(token), eq("jkt123")))
                .thenThrow(new InvalidAccessTokenException());

        filter.doFilter(request, response, filterChain);

        org.junit.jupiter.api.Assertions.assertEquals(401, response.getStatus());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/auth/login",
            "/api/auth/register",
            "/swagger-ui.html",
            "/api/health",
            "/api/health/check",
            "/swagger-ui/index.html",
            "/v3/api-docs",
            "/v3/api-docs/swagger-config"
    })
    void shouldNotFilterPublicPaths(String path) {
        request.setRequestURI(path);
        request.setServletPath(path);
        assertTrue(filter.shouldNotFilter(request));
    }

    @Test
    void shouldNotFilterOptionsMethod() {
        request.setMethod(HttpMethod.OPTIONS.name());
        request.setRequestURI("/api/users/123");
        assertTrue(filter.shouldNotFilter(request));
    }

    @Test
    void shouldFilterProtectedPath() {
        request.setRequestURI("/api/users/123/bank-accounts");
        request.setServletPath("/api/users/123/bank-accounts");
        assertFalse(filter.shouldNotFilter(request));
    }
}
