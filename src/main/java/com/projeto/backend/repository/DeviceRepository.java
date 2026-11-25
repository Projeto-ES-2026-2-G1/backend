package com.projeto.backend.repository;

import com.projeto.backend.model.Device;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeviceRepository extends JpaRepository<Device, UUID> {

    Optional<Device> findByUser_IdAndJkt(UUID userId, String jkt);

    @Modifying
    @Query("DELETE FROM Device device WHERE device.lastSeenAt < :cutoff")
    int deleteLastSeenAtBefore(@Param("cutoff") Instant cutoff);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            INSERT INTO devices (user_id, jkt, user_agent)
            VALUES (:userId, :jkt, left(CAST(:userAgent AS VARCHAR), 255))
            ON CONFLICT (user_id, jkt)
            DO UPDATE SET user_agent = EXCLUDED.user_agent, last_seen_at = now()
            """, nativeQuery = true)
    int upsert(@Param("userId") UUID userId, @Param("jkt") String jkt, @Param("userAgent") String userAgent);
}
