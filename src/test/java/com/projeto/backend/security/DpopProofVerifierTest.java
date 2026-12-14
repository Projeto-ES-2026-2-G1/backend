package com.projeto.backend.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.gen.ECKeyGenerator;
import com.nimbusds.jose.util.Base64URL;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.projeto.backend.exception.InvalidDpopProofException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DpopProofVerifierTest {

    private static final Instant NOW = Instant.parse("2026-11-23T12:00:00Z");
    private static final URI REQUEST_URI = URI.create("https://simplimei.lan/api/users/123/bank-accounts");
    private static final String ACCESS_TOKEN = "access-token-value";

    private final DpopProofVerifier verifier = new DpopProofVerifier(
            Clock.fixed(NOW, ZoneOffset.UTC), Duration.ofMinutes(2), Duration.ofMinutes(1));

    private ECKey deviceKey;

    @BeforeEach
    void setUp() throws JOSEException {
        deviceKey = new ECKeyGenerator(Curve.P_256).generate();
    }

    @Test
    void shouldAcceptValidProofAndReturnKeyThumbprint() throws Exception {
        String jti = UUID.randomUUID().toString();

        VerifiedDpopProof result = verifier.verify(
                proof(validClaims().jwtID(jti).build()), "GET", REQUEST_URI, ACCESS_TOKEN);

        assertEquals(deviceKey.computeThumbprint().toString(), result.jkt());
        assertEquals(43, result.jkt().length());
        assertEquals(jti, result.jti());
        assertEquals(NOW.plus(Duration.ofMinutes(3)), result.expiresAt());
    }

    @Test
    void shouldAcceptLoginProofWithoutAccessToken() throws Exception {
        URI loginUri = URI.create("https://simplimei.lan/api/auth/login");
        JWTClaimsSet claims = validClaims()
                .claim("htm", "POST")
                .claim("htu", loginUri.toString())
                .claim("ath", null)
                .build();

        assertDoesNotThrow(() -> verifier.verify(proof(claims), "POST", loginUri, null));
    }

    @Test
    void shouldIgnoreQueryAndNormalizeSchemeHostAndDefaultPort() throws Exception {
        URI requestUri = URI.create("HTTPS://SimpliMEI.lan:443/api/users/123/bank-accounts?page=2");

        assertDoesNotThrow(() -> verifier.verify(proof(validClaims().build()), "GET", requestUri, ACCESS_TOKEN));
    }

    @ParameterizedTest
    @ValueSource(longs = {-180, 0, 60})
    void shouldAcceptIssueTimeInsideWindow(long offsetSeconds) throws Exception {
        String proof = proof(validClaims().issueTime(Date.from(NOW.plusSeconds(offsetSeconds))).build());

        assertDoesNotThrow(() -> verifier.verify(proof, "GET", REQUEST_URI, ACCESS_TOKEN));
    }

    @ParameterizedTest
    @ValueSource(longs = {-181, 61})
    void shouldRejectIssueTimeOutsideWindow(long offsetSeconds) throws Exception {
        assertRejected(proof(validClaims().issueTime(Date.from(NOW.plusSeconds(offsetSeconds))).build()));
    }

    @Test
    void shouldRejectMissingIssueTime() throws Exception {
        assertRejected(proof(validClaims().issueTime(null).build()));
    }

    @Test
    void shouldRejectProofSignedByAnotherKey() throws Exception {
        ECKey attackerKey = new ECKeyGenerator(Curve.P_256).generate();

        assertRejected(sign(validHeader(deviceKey).build(), validClaims().build(), attackerKey));
    }

    @Test
    void shouldRejectWrongType() throws Exception {
        assertRejected(sign(validHeader(deviceKey).type(JOSEObjectType.JWT).build(), validClaims().build(), deviceKey));
    }

    @Test
    void shouldRejectHeaderWithoutKey() throws Exception {
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.ES256).type(DpopProofVerifier.DPOP_TYPE).build();

        assertRejected(sign(header, validClaims().build(), deviceKey));
    }

    @Test
    void shouldRejectAlgorithmOtherThanEs256() throws Exception {
        ECKey p384Key = new ECKeyGenerator(Curve.P_384).generate();
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.ES384)
                .type(DpopProofVerifier.DPOP_TYPE)
                .jwk(p384Key.toPublicJWK())
                .build();

        assertRejected(sign(header, validClaims().build(), p384Key));
    }

    @Test
    void shouldRejectDifferentMethod() throws Exception {
        assertRejected(proof(validClaims().claim("htm", "POST").build()));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://simplimei.lan/api/users/999/bank-accounts",
            "http://simplimei.lan/api/users/123/bank-accounts",
            "https://evil.example/api/users/123/bank-accounts",
            "https://simplimei.lan:8443/api/users/123/bank-accounts",
            "/api/users/123/bank-accounts",
            "not a uri"
    })
    void shouldRejectDifferentUri(String htu) throws Exception {
        assertRejected(proof(validClaims().claim("htu", htu).build()));
    }

    @Test
    void shouldRejectMissingJti() throws Exception {
        assertRejected(proof(validClaims().jwtID(null).build()));
    }

    @Test
    void shouldRejectOversizedJti() throws Exception {
        assertRejected(proof(validClaims().jwtID("j".repeat(65)).build()));
    }

    @Test
    void shouldRejectMissingAccessTokenHash() throws Exception {
        assertRejected(proof(validClaims().claim("ath", null).build()));
    }

    @Test
    void shouldRejectHashOfAnotherAccessToken() throws Exception {
        assertRejected(proof(validClaims().claim("ath", ath("another-token")).build()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "not-a-jwt", "a.b.c"})
    void shouldRejectMalformedProof(String proof) {
        assertRejected(proof);
    }

    @Test
    void shouldRejectMissingOrOversizedProof() {
        assertRejected(null);
        assertRejected("a".repeat(4097));
    }

    @Test
    void shouldNotExposeRejectionReasonInMessage() throws Exception {
        InvalidDpopProofException exception = assertThrows(InvalidDpopProofException.class,
                () -> verifier.verify(proof(validClaims().build()), "DELETE", REQUEST_URI, ACCESS_TOKEN));

        assertEquals("Invalid DPoP proof", exception.getMessage());
        assertEquals("htm mismatch", exception.getReason());
    }

    @Test
    void shouldRejectInvalidDurations() {
        Clock clock = Clock.systemUTC();

        assertThrows(IllegalArgumentException.class,
                () -> new DpopProofVerifier(clock, Duration.ZERO, Duration.ofMinutes(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new DpopProofVerifier(clock, Duration.ofMinutes(2), Duration.ofSeconds(-1)));
    }

    @Test
    void shouldNormalizeUriPortsAndPaths() {
        assertEquals(
                "http://simplimei.lan/api",
                DpopProofVerifier.normalize(URI.create("HTTP://SimpliMEI.lan:80/api")));
        assertEquals(
                "https://simplimei.lan/api",
                DpopProofVerifier.normalize(URI.create("HTTPS://SimpliMEI.lan:443/api")));
        assertEquals(
                "http://simplimei.lan:8080/api",
                DpopProofVerifier.normalize(URI.create("http://simplimei.lan:8080/api")));
        assertEquals("http://simplimei.lan/", DpopProofVerifier.normalize(URI.create("http://simplimei.lan")));
        assertEquals("http://simplimei.lan/", DpopProofVerifier.normalize(URI.create("http://simplimei.lan/")));
    }

    @Test
    void shouldRejectNonAbsoluteUriInNormalize() {
        assertThrows(InvalidDpopProofException.class, () -> DpopProofVerifier.normalize(URI.create("/relative/path")));
        assertThrows(
                InvalidDpopProofException.class,
                () -> DpopProofVerifier.normalize(URI.create("mailto:test@example.com")));
    }

    @Test
    void shouldRejectMissingTypeInHeader() throws Exception {
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.ES256)
                .type(null)
                .jwk(deviceKey.toPublicJWK())
                .build();
        assertRejected(sign(header, validClaims().build(), deviceKey));
    }

    @Test
    void shouldRejectRsaJwkInHeader() throws Exception {
        var rsaKey = new com.nimbusds.jose.jwk.gen.RSAKeyGenerator(2048).generate();
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.ES256)
                .type(DpopProofVerifier.DPOP_TYPE)
                .jwk(rsaKey.toPublicJWK())
                .build();
        assertRejected(sign(header, validClaims().build(), deviceKey));
    }

    @Test
    void shouldRejectBlankJti() throws Exception {
        assertRejected(proof(validClaims().jwtID("").build()));
        assertRejected(proof(validClaims().jwtID("   ").build()));
    }

    @Test
    void shouldRejectNullHtu() throws Exception {
        JWTClaimsSet claims = validClaims().claim("htu", null).build();
        assertRejected(proof(claims));
    }

    @Test
    void shouldRejectInvalidUriSyntaxInHtu() throws Exception {
        JWTClaimsSet claims = validClaims().claim("htu", "http://[::1").build();
        assertRejected(proof(claims));
    }

    @Test
    void shouldRejectNonStringClaim() throws Exception {
        JWTClaimsSet claims = validClaims().claim("htm", 123).build();
        assertRejected(proof(claims));
    }

    @Test
    void shouldRejectMalformedClaims() throws Exception {
        JWSHeader header = validHeader(deviceKey).build();
        JWTClaimsSet claims = validClaims().build();
        SignedJWT jwt = new SignedJWT(header, claims);
        jwt.sign(new ECDSASigner(deviceKey));
        String serialized = jwt.serialize();
        String[] parts = serialized.split("\\.");
        String malformed = parts[0] + ".not-json-claims." + parts[2];
        assertRejected(malformed);
    }

    private JWTClaimsSet.Builder validClaims() throws Exception {
        return new JWTClaimsSet.Builder()
                .claim("htm", "GET")
                .claim("htu", REQUEST_URI.toString())
                .issueTime(Date.from(NOW))
                .jwtID(UUID.randomUUID().toString())
                .claim("ath", ath(ACCESS_TOKEN));
    }

    private static JWSHeader.Builder validHeader(ECKey key) {
        return new JWSHeader.Builder(JWSAlgorithm.ES256)
                .type(DpopProofVerifier.DPOP_TYPE)
                .jwk(key.toPublicJWK());
    }

    private String proof(JWTClaimsSet claims) throws JOSEException {
        return sign(validHeader(deviceKey).build(), claims, deviceKey);
    }

    private static String sign(JWSHeader header, JWTClaimsSet claims, ECKey signingKey) throws JOSEException {
        SignedJWT jwt = new SignedJWT(header, claims);
        jwt.sign(new ECDSASigner(signingKey));
        return jwt.serialize();
    }

    private static String ath(String accessToken) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(accessToken.getBytes(StandardCharsets.US_ASCII));
        return Base64URL.encode(hash).toString();
    }

    private void assertRejected(String proof) {
        assertThrows(InvalidDpopProofException.class,
                () -> verifier.verify(proof, "GET", REQUEST_URI, ACCESS_TOKEN));
    }
}
