package com.projeto.backend.security;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.services.AccessTokenService;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ForwardedHeadersIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";
    private static final String PUBLIC_URL = "https://simplimei.lan/api/auth/me";

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository users;

    @Autowired
    private AccessTokenService accessTokenService;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final DpopTestSupport device = new DpopTestSupport();
    private User user;
    private String token;

    @BeforeEach
    void setUp() {
        user = users.saveAndFlush(new User(
                String.format("%011d", ThreadLocalRandom.current().nextLong(100_000_000_000L)),
                "Usuário Atrás do Proxy",
                PASSWORD_HASH,
                UUID.randomUUID() + "@example.com",
                null));
        token = accessTokenService.issueToken(user.getId(), device.binding()).token();
    }

    @AfterEach
    void cleanUp() {
        users.deleteById(user.getId());
    }

    @Test
    void shouldMatchHtuWithPublicUrlForwardedByTrustedProxy() throws Exception {
        HttpRequest request = authenticatedRequest()
                .header("X-Forwarded-Proto", "https")
                .header("X-Forwarded-Host", "simplimei.lan")
                .header("X-Forwarded-Port", "443")
                .build();

        assertEquals(200, httpClient.send(request, HttpResponse.BodyHandlers.discarding()).statusCode());
    }

    @Test
    void shouldRejectPublicUrlProofWithoutForwardedHeaders() throws Exception {
        assertEquals(401, httpClient.send(authenticatedRequest().build(), HttpResponse.BodyHandlers.discarding())
                .statusCode());
    }

    private HttpRequest.Builder authenticatedRequest() {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/auth/me"))
                .header(HttpHeaders.AUTHORIZATION, "DPoP " + token)
                .header(DpopProofService.DPOP_HEADER, device.proof("GET", PUBLIC_URL, token))
                .GET();
    }
}
