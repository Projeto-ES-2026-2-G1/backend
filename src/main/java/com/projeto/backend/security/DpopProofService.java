package com.projeto.backend.security;

import com.projeto.backend.exception.InvalidDpopProofException;
import com.projeto.backend.repository.DpopProofJtiRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

@Service
public class DpopProofService {

    public static final String DPOP_HEADER = "DPoP";

    private final DpopProofVerifier verifier;
    private final DpopProofJtiRepository jtiRepository;

    public DpopProofService(DpopProofVerifier verifier, DpopProofJtiRepository jtiRepository) {
        this.verifier = verifier;
        this.jtiRepository = jtiRepository;
    }

    public VerifiedDpopProof validate(HttpServletRequest request, String accessToken) {
        VerifiedDpopProof proof = verifier.verify(
                request.getHeader(DPOP_HEADER),
                request.getMethod(),
                requestUri(request),
                accessToken);
        if (!jtiRepository.registerIfAbsent(proof.jkt(), proof.jti(), proof.expiresAt())) {
            throw new InvalidDpopProofException("replayed jti");
        }
        return proof;
    }

    public DeviceBinding bindDevice(HttpServletRequest request) {
        VerifiedDpopProof proof = validate(request, null);
        return new DeviceBinding(proof.jkt(), request.getHeader(HttpHeaders.USER_AGENT));
    }

    private static URI requestUri(HttpServletRequest request) {
        try {
            return URI.create(request.getRequestURL().toString());
        } catch (IllegalArgumentException ex) {
            throw new InvalidDpopProofException("invalid request URL", ex);
        }
    }
}
