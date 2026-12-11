package com.projeto.backend.security;

import com.projeto.backend.exception.InvalidDpopProofException;
import com.projeto.backend.repository.DpopProofJtiRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.time.Instant;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DpopProofServiceTest {

    @Mock
    private DpopProofVerifier verifier;

    @Mock
    private DpopProofJtiRepository jtiRepository;

    @InjectMocks
    private DpopProofService dpopProofService;

    @Mock
    private HttpServletRequest request;

    @Test
    void shouldThrowWhenProofHeaderIsMissing() {
        when(request.getHeaders(DpopProofService.DPOP_HEADER)).thenReturn(null);
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURL()).thenReturn(new StringBuffer("https://example.com/api"));
        when(verifier.verify(eq(null), eq("GET"), eq(URI.create("https://example.com/api")), eq("token")))
                .thenThrow(new InvalidDpopProofException("missing or oversized proof"));
        assertThrows(InvalidDpopProofException.class, () -> dpopProofService.validate(request, "token"));
    }

    @Test
    void shouldThrowWhenMultipleProofHeadersPresent() {
        Enumeration<String> headers = Collections.enumeration(List.of("proof1", "proof2"));
        when(request.getHeaders(DpopProofService.DPOP_HEADER)).thenReturn(headers);

        InvalidDpopProofException ex = assertThrows(InvalidDpopProofException.class,
                () -> dpopProofService.validate(request, "token"));
        assertEquals("multiple DPoP headers", ex.getReason());
    }

    @Test
    void shouldThrowWhenRequestUrlIsInvalid() {
        Enumeration<String> headers = Collections.enumeration(List.of("proof1"));
        when(request.getHeaders(DpopProofService.DPOP_HEADER)).thenReturn(headers);
        when(request.getRequestURL()).thenReturn(new StringBuffer("http://invalid uri with spaces"));

        InvalidDpopProofException ex = assertThrows(InvalidDpopProofException.class,
                () -> dpopProofService.validate(request, "token"));
        assertEquals("invalid request URL", ex.getReason());
    }

    @Test
    void shouldThrowWhenJtiIsReplayed() {
        Enumeration<String> headers = Collections.enumeration(List.of("proof1"));
        when(request.getHeaders(DpopProofService.DPOP_HEADER)).thenReturn(headers);
        when(request.getRequestURL()).thenReturn(new StringBuffer("https://example.com/api"));
        when(request.getMethod()).thenReturn("GET");

        VerifiedDpopProof proof = new VerifiedDpopProof("jkt123", "jti123", Instant.now().plusSeconds(60));
        when(verifier.verify("proof1", "GET", URI.create("https://example.com/api"), "token"))
                .thenReturn(proof);
        when(jtiRepository.registerIfAbsent("jkt123", "jti123", proof.expiresAt())).thenReturn(false);

        InvalidDpopProofException ex = assertThrows(InvalidDpopProofException.class,
                () -> dpopProofService.validate(request, "token"));
        assertEquals("replayed jti", ex.getReason());
    }

    @Test
    void shouldSuccessfullyValidateAndBindDevice() {
        Enumeration<String> headers = Collections.enumeration(List.of("proof1"));
        when(request.getHeaders(DpopProofService.DPOP_HEADER)).thenReturn(headers);
        when(request.getRequestURL()).thenReturn(new StringBuffer("https://example.com/api"));
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader(HttpHeaders.USER_AGENT)).thenReturn("Mozilla");

        VerifiedDpopProof proof = new VerifiedDpopProof("jkt123", "jti123", Instant.now().plusSeconds(60));
        when(verifier.verify("proof1", "GET", URI.create("https://example.com/api"), null))
                .thenReturn(proof);
        when(jtiRepository.registerIfAbsent("jkt123", "jti123", proof.expiresAt())).thenReturn(true);

        DeviceBinding binding = dpopProofService.bindDevice(request);
        assertNotNull(binding);
        assertEquals("jkt123", binding.jkt());
        assertEquals("Mozilla", binding.userAgent());
    }
}
