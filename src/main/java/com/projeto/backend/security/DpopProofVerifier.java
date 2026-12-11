package com.projeto.backend.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.ECDSAVerifier;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.util.Base64URL;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.projeto.backend.exception.InvalidDpopProofException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DpopProofVerifier {

    static final JOSEObjectType DPOP_TYPE = new JOSEObjectType("dpop+jwt");
    private static final int MAX_PROOF_LENGTH = 4096;
    private static final int MAX_JTI_LENGTH = 64;

    private final Clock clock;
    private final Duration maxAge;
    private final Duration clockSkew;

    @Autowired
    public DpopProofVerifier(
            @Value("${dpop.max-age:PT2M}") Duration maxAge,
            @Value("${dpop.clock-skew:PT5M}") Duration clockSkew) {
        this(Clock.systemUTC(), maxAge, clockSkew);
    }

    DpopProofVerifier(Clock clock, Duration maxAge, Duration clockSkew) {
        if (maxAge.isZero() || maxAge.isNegative()) {
            throw new IllegalArgumentException("DPoP max age must be positive");
        }
        if (clockSkew.isNegative()) {
            throw new IllegalArgumentException("DPoP clock skew must not be negative");
        }
        this.clock = clock;
        this.maxAge = maxAge;
        this.clockSkew = clockSkew;
    }

    public VerifiedDpopProof verify(String proof, String method, URI requestUri, String accessToken) {
        if (proof == null || proof.isBlank() || proof.length() > MAX_PROOF_LENGTH) {
            throw new InvalidDpopProofException("missing or oversized proof");
        }
        SignedJWT jwt = parse(proof);
        ECKey publicKey = verifyHeaderAndSignature(jwt);
        JWTClaimsSet claims = readClaims(jwt);
        verifyMethodAndUri(claims, method, requestUri);
        Instant issuedAt = verifyIssuedAt(claims);
        String jti = verifyJti(claims);
        if (accessToken != null) {
            verifyAccessTokenHash(claims, accessToken);
        }
        return new VerifiedDpopProof(thumbprint(publicKey), jti, issuedAt.plus(maxAge).plus(clockSkew));
    }

    private static SignedJWT parse(String proof) {
        try {
            return SignedJWT.parse(proof);
        } catch (ParseException ex) {
            throw new InvalidDpopProofException("malformed proof", ex);
        }
    }

    private static ECKey verifyHeaderAndSignature(SignedJWT jwt) {
        JWSHeader header = jwt.getHeader();
        if (!DPOP_TYPE.equals(header.getType())) {
            throw new InvalidDpopProofException("unexpected typ");
        }
        if (!JWSAlgorithm.ES256.equals(header.getAlgorithm())) {
            throw new InvalidDpopProofException("unexpected alg");
        }
        if (!(header.getJWK() instanceof ECKey publicKey) || !Curve.P_256.equals(publicKey.getCurve())) {
            throw new InvalidDpopProofException("missing or unsupported jwk");
        }
        try {
            if (!jwt.verify(new ECDSAVerifier(publicKey))) {
                throw new InvalidDpopProofException("invalid signature");
            }
        } catch (JOSEException ex) {
            throw new InvalidDpopProofException("signature verification failed", ex);
        }
        return publicKey;
    }

    private static JWTClaimsSet readClaims(SignedJWT jwt) {
        try {
            return jwt.getJWTClaimsSet();
        } catch (ParseException ex) {
            throw new InvalidDpopProofException("malformed claims", ex);
        }
    }

    private static void verifyMethodAndUri(JWTClaimsSet claims, String method, URI requestUri) {
        if (!method.equals(stringClaim(claims, "htm"))) {
            throw new InvalidDpopProofException("htm mismatch");
        }
        String htu = stringClaim(claims, "htu");
        if (htu == null || !normalize(parseUri(htu)).equals(normalize(requestUri))) {
            throw new InvalidDpopProofException("htu mismatch");
        }
    }

    private Instant verifyIssuedAt(JWTClaimsSet claims) {
        Date issueTime = claims.getIssueTime();
        if (issueTime == null) {
            throw new InvalidDpopProofException("missing iat");
        }
        Instant issuedAt = issueTime.toInstant();
        Instant now = clock.instant();
        if (issuedAt.isAfter(now.plus(clockSkew)) || issuedAt.isBefore(now.minus(maxAge).minus(clockSkew))) {
            throw new InvalidDpopProofException("iat outside accepted window");
        }
        return issuedAt;
    }

    private static String verifyJti(JWTClaimsSet claims) {
        String jti = claims.getJWTID();
        if (jti == null || jti.isBlank() || jti.length() > MAX_JTI_LENGTH) {
            throw new InvalidDpopProofException("missing or oversized jti");
        }
        return jti;
    }

    private static void verifyAccessTokenHash(JWTClaimsSet claims, String accessToken) {
        String ath = stringClaim(claims, "ath");
        String expected = Base64URL.encode(sha256(accessToken)).toString();
        if (ath == null || !MessageDigest.isEqual(
                ath.getBytes(StandardCharsets.US_ASCII), expected.getBytes(StandardCharsets.US_ASCII))) {
            throw new InvalidDpopProofException("ath mismatch");
        }
    }

    private static String stringClaim(JWTClaimsSet claims, String name) {
        try {
            return claims.getStringClaim(name);
        } catch (ParseException ex) {
            throw new InvalidDpopProofException("claim " + name + " is not a string", ex);
        }
    }

    private static URI parseUri(String value) {
        try {
            return URI.create(value);
        } catch (IllegalArgumentException ex) {
            throw new InvalidDpopProofException("htu is not a valid URI", ex);
        }
    }

    static String normalize(URI uri) {
        if (uri.getScheme() == null || uri.getHost() == null) {
            throw new InvalidDpopProofException("URI must be absolute");
        }
        String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        int port = uri.getPort();
        if (("http".equals(scheme) && port == 80) || ("https".equals(scheme) && port == 443)) {
            port = -1;
        }
        String path = uri.getRawPath() == null || uri.getRawPath().isEmpty() ? "/" : uri.getRawPath();
        return scheme + "://" + host + (port == -1 ? "" : ":" + port) + path;
    }

    private static String thumbprint(ECKey publicKey) {
        try {
            return publicKey.computeThumbprint().toString();
        } catch (JOSEException ex) {
            throw new InvalidDpopProofException("cannot compute jwk thumbprint", ex);
        }
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.US_ASCII));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
