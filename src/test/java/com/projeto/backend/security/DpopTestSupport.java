package com.projeto.backend.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.gen.ECKeyGenerator;
import com.nimbusds.jose.util.Base64URL;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

public final class DpopTestSupport {

    private final ECKey key;

    public DpopTestSupport() {
        try {
            this.key = new ECKeyGenerator(Curve.P_256).generate();
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public String jkt() {
        try {
            return key.computeThumbprint().toString();
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public DeviceBinding binding() {
        return new DeviceBinding(jkt(), "JUnit");
    }

    public RequestPostProcessor authorization(String accessToken) {
        return request -> {
            request.addHeader(HttpHeaders.AUTHORIZATION, "DPoP " + accessToken);
            request.addHeader(DpopProofService.DPOP_HEADER,
                    proof(request.getMethod(), request.getRequestURL().toString(), accessToken));
            return request;
        };
    }

    public RequestPostProcessor proof() {
        return request -> {
            request.addHeader(DpopProofService.DPOP_HEADER,
                    proof(request.getMethod(), request.getRequestURL().toString(), null));
            return request;
        };
    }

    public String proof(String method, String url, String accessToken) {
        JWTClaimsSet.Builder claims = new JWTClaimsSet.Builder()
                .claim("htm", method)
                .claim("htu", url)
                .issueTime(new Date())
                .jwtID(UUID.randomUUID().toString());
        if (accessToken != null) {
            claims.claim("ath", Base64URL.encode(sha256(accessToken)).toString());
        }
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.ES256)
                .type(DpopProofVerifier.DPOP_TYPE)
                .jwk(key.toPublicJWK())
                .build();
        SignedJWT jwt = new SignedJWT(header, claims.build());
        try {
            jwt.sign(new ECDSASigner(key));
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
        return jwt.serialize();
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.US_ASCII));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
