package com.projeto.backend.security;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.UserRepository;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DpopAuthenticationFilterPathTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository users;

    private User user;

    @BeforeEach
    void setUp() {
        user = users.saveAndFlush(new User(
                String.format("%011d", ThreadLocalRandom.current().nextLong(100_000_000_000L)),
                "Usuário de Caminho",
                PASSWORD_HASH,
                UUID.randomUUID() + "@example.com",
                null));
    }

    @AfterEach
    void cleanUp() {
        users.deleteById(user.getId());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/health/../users/%s/bank-accounts",
            "/api/health/%%2e%%2e/users/%s/bank-accounts",
            "/api/health;x=y/../users/%s/bank-accounts",
            "/api/auth/login/../../users/%s/bank-accounts",
            "/swagger-ui/../api/users/%s/bank-accounts"
    })
    void shouldNotBypassAuthenticationThroughPublicPrefixes(String pathTemplate) throws Exception {
        int status = rawGetStatus(pathTemplate.formatted(user.getId()));

        assertTrue(status == 400 || status == 401, "unexpected status " + status);
    }

    private int rawGetStatus(String rawPath) throws Exception {
        try (Socket socket = new Socket("localhost", port)) {
            OutputStream out = socket.getOutputStream();
            out.write(("GET " + rawPath + " HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n")
                    .getBytes(StandardCharsets.US_ASCII));
            out.flush();
            String statusLine = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII)).readLine();
            if (statusLine == null) {
                throw new IllegalStateException("Empty HTTP response for path: " + rawPath);
            }
            return Integer.parseInt(statusLine.split(" ")[1]);
        }
    }
}
