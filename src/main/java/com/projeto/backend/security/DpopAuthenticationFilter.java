package com.projeto.backend.security;

import com.projeto.backend.exception.InvalidAccessTokenException;
import com.projeto.backend.exception.InvalidDpopProofException;
import com.projeto.backend.services.AccessTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

public class DpopAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(DpopAuthenticationFilter.class);
    private static final String SCHEME_PREFIX = "DPoP ";
    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/auth/login",
            "/api/auth/register",
            "/swagger-ui.html");
    private static final List<String> PUBLIC_PREFIXES = List.of(
            "/api/health",
            "/swagger-ui",
            "/v3/api-docs");

    private final DpopProofService dpopProofService;
    private final AccessTokenService accessTokenService;

    public DpopAuthenticationFilter(DpopProofService dpopProofService, AccessTokenService accessTokenService) {
        this.dpopProofService = dpopProofService;
        this.accessTokenService = accessTokenService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        String path = applicationPath(request);
        return PUBLIC_PATHS.contains(path)
                || PUBLIC_PREFIXES.stream().anyMatch(prefix -> path.equals(prefix) || path.startsWith(prefix + "/"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String accessToken = accessToken(request);
        if (accessToken == null) {
            logger.warn("Request rejected: missing DPoP authorization");
            reject(response);
            return;
        }
        try {
            VerifiedDpopProof proof = dpopProofService.validate(request, accessToken);
            AuthenticatedPrincipal principal = accessTokenService.authenticate(accessToken, proof.jkt());
            request.setAttribute(AuthenticatedPrincipal.REQUEST_ATTRIBUTE, principal);
        } catch (InvalidDpopProofException ex) {
            logger.warn("Request rejected: DPoP proof {}", ex.getReason());
            reject(response);
            return;
        } catch (InvalidAccessTokenException ex) {
            logger.warn("Request rejected: invalid access token");
            reject(response);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private static String applicationPath(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        return request.getServletPath() + (pathInfo == null ? "" : pathInfo);
    }

    private static String accessToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null
                || !authorization.regionMatches(true, 0, SCHEME_PREFIX, 0, SCHEME_PREFIX.length())) {
            return null;
        }
        String token = authorization.substring(SCHEME_PREFIX.length()).trim();
        return token.isEmpty() ? null : token;
    }

    private static void reject(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "DPoP algs=\"ES256\"");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"error\":\"Unauthorized\"}");
    }
}
