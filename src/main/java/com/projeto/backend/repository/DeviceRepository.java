package com.projeto.backend.repository;

import com.projeto.backend.model.Device;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceRepository extends JpaRepository<Device, UUID> {

    Optional<Device> findByUser_IdAndJkt(UUID userId, String jkt);
}
