package com.projeto.backend.repository;

import com.projeto.backend.AbstractIntegrationTest;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(DpopProofJtiRepository.class)
class DpopProofJtiRepositoryIntegrationTest extends AbstractIntegrationTest {

    private static final String JKT_A = "a".repeat(43);
    private static final String JKT_B = "b".repeat(43);
    private static final String JKT_CLEANUP = "c".repeat(43);

    @Autowired
    private DpopProofJtiRepository jtis;

    private static Instant inThreeMinutes() {
        return Instant.now().plus(Duration.ofMinutes(3));
    }

    @Test
    void shouldAcceptNewJtiAndRejectReplay() {
        assertTrue(jtis.registerIfAbsent(JKT_A, "jti-1", inThreeMinutes()));
        assertFalse(jtis.registerIfAbsent(JKT_A, "jti-1", inThreeMinutes()));
    }

    @Test
    void shouldScopeJtiByKey() {
        assertTrue(jtis.registerIfAbsent(JKT_A, "jti-2", inThreeMinutes()));
        assertTrue(jtis.registerIfAbsent(JKT_B, "jti-2", inThreeMinutes()));
    }

    @Test
    void shouldDeleteOnlyExpiredJtis() {
        Instant now = Instant.now();
        jtis.registerIfAbsent(JKT_CLEANUP, "expired", now.minus(Duration.ofMinutes(10)));
        jtis.registerIfAbsent(JKT_CLEANUP, "valid", now.plus(Duration.ofMinutes(3)));

        jtis.deleteExpiredBefore(now);

        assertTrue(jtis.registerIfAbsent(JKT_CLEANUP, "expired", now.plus(Duration.ofMinutes(3))));
        assertFalse(jtis.registerIfAbsent(JKT_CLEANUP, "valid", now.plus(Duration.ofMinutes(3))));
    }
}
