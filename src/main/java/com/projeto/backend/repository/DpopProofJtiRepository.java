package com.projeto.backend.repository;

import java.sql.Timestamp;
import java.time.Instant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DpopProofJtiRepository {

    private final JdbcTemplate jdbcTemplate;

    public DpopProofJtiRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean registerIfAbsent(String jkt, String jti, Instant expiresAt) {
        int inserted = jdbcTemplate.update(
                "INSERT INTO dpop_proof_jtis (jkt, jti, expires_at) VALUES (?, ?, ?) ON CONFLICT DO NOTHING",
                jkt, jti, Timestamp.from(expiresAt));
        return inserted == 1;
    }

    public int deleteExpiredBefore(Instant cutoff) {
        return jdbcTemplate.update(
                "DELETE FROM dpop_proof_jtis WHERE expires_at < ?", Timestamp.from(cutoff));
    }
}
