package com.projeto.backend.repository;

import com.projeto.backend.model.AccessToken;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccessTokenRepository extends JpaRepository<AccessToken, UUID> {

    Optional<AccessToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("DELETE FROM AccessToken token WHERE token.lastRequestedAt < :cutoff")
    int deleteLastRequestedAtBefore(@Param("cutoff") Instant cutoff);
}
