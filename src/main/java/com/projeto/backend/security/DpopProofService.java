package com.projeto.backend.security;

import com.projeto.backend.exception.InvalidDpopProofException;
import com.projeto.backend.repository.DpopProofJtiRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.Enumeration;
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
                singleProofHeader(request),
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

    private static String singleProofHeader(HttpServletRequest request) {
        Enumeration<String> values = request.getHeaders(DPOP_HEADER);
        if (values == null || !values.hasMoreElements()) {
            return null;
        }
        String proof = values.nextElement();
        if (values.hasMoreElements()) {
            throw new InvalidDpopProofException("multiple DPoP headers");
        }
        return proof;
    }

    private static URI requestUri(HttpServletRequest request) {
        try {
            return URI.create(request.getRequestURL().toString());
        } catch (IllegalArgumentException ex) {
            throw new InvalidDpopProofException("invalid request URL", ex);
        }
    }
}
