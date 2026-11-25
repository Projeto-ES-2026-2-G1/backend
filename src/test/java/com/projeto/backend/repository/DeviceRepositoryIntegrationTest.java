package com.projeto.backend.repository;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.AccessToken;
import com.projeto.backend.model.Device;
import com.projeto.backend.model.User;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class DeviceRepositoryIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";
    private static final String JKT = "a".repeat(43);

    @Autowired
    private DeviceRepository devices;

    @Autowired
    private UserRepository users;

    @Autowired
    private AccessTokenRepository accessTokens;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private User createUser(String document, String email) {
        return users.saveAndFlush(new User(document, "Maria Silva", PASSWORD_HASH, email, null));
    }

    @Test
    void shouldPersistDeviceAndFindItByUserAndJkt() {
        User owner = createUser("22345678901", "device1@example.com");

        Device saved = devices.saveAndFlush(new Device(owner, JKT, "Mozilla/5.0"));

        assertNotNull(saved.getId());
        assertEquals(saved.getId(),
                devices.findByUser_IdAndJkt(owner.getId(), JKT).orElseThrow().getId());
    }

    @Test
    void shouldRejectSameKeyTwiceForSameUser() {
        User owner = createUser("22345678902", "device2@example.com");
        devices.saveAndFlush(new Device(owner, JKT, null));
        Device duplicate = new Device(owner, JKT, null);

        assertThrows(DataIntegrityViolationException.class, () -> devices.saveAndFlush(duplicate));
    }

    @Test
    void shouldAllowSameKeyForDifferentUsers() {
        User first = createUser("22345678903", "device3@example.com");
        User second = createUser("22345678904", "device4@example.com");

        devices.saveAndFlush(new Device(first, JKT, null));
        devices.saveAndFlush(new Device(second, JKT, null));

        assertTrue(devices.findByUser_IdAndJkt(first.getId(), JKT).isPresent());
        assertTrue(devices.findByUser_IdAndJkt(second.getId(), JKT).isPresent());
    }

    @Test
    void shouldRejectJktWithWrongLength() {
        User owner = createUser("22345678905", "device5@example.com");
        Device invalid = new Device(owner, "a".repeat(42), null);

        assertThrows(DataIntegrityViolationException.class, () -> devices.saveAndFlush(invalid));
    }

    @Test
    void shouldDeleteOnlyDevicesNotSeenSinceCutoffAndTheirTokens() {
        User owner = createUser("22345678907", "device7@example.com");
        Instant now = Instant.now();
        Device inactive = new Device(owner, JKT, null);
        inactive.markSeen(now.minus(Duration.ofDays(31)));
        Device active = new Device(owner, "b".repeat(43), null);
        devices.saveAllAndFlush(List.of(inactive, active));
        accessTokens.saveAndFlush(new AccessToken("c".repeat(64), inactive));
        accessTokens.saveAndFlush(new AccessToken("d".repeat(64), active));

        int deleted = devices.deleteLastSeenAtBefore(now.minus(Duration.ofDays(30)));

        assertEquals(1, deleted);
        assertEquals(1, countRows("devices", owner));
        assertEquals(1, countRows("access_tokens", owner));
        assertTrue(devices.findByUser_IdAndJkt(owner.getId(), "b".repeat(43)).isPresent());
    }

    private int countRows(String table, User user) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE user_id = ?", Integer.class, user.getId());
    }

    @Test
    void shouldDeleteDevicesWhenOwnerIsDeleted() {
        User owner = createUser("22345678906", "device6@example.com");
        Device device = devices.saveAndFlush(new Device(owner, JKT, null));

        jdbcTemplate.update("DELETE FROM users WHERE id = ?", owner.getId());

        Integer remainingDevices = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM devices WHERE id = ?",
                Integer.class,
                device.getId());
        assertEquals(0, remainingDevices);
    }
}
