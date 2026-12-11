package com.projeto.backend.model;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class DeviceTest {

    private static final String JKT = "a".repeat(43);

    @Test
    void shouldCreateDeviceWithSameCreationAndLastSeenInstant() {
        User user = new User();

        Device device = new Device(user, JKT, "Mozilla/5.0");

        assertNull(device.getId());
        assertSame(user, device.getUser());
        assertEquals(JKT, device.getJkt());
        assertEquals("Mozilla/5.0", device.getUserAgent());
        assertEquals(device.getCreatedAt(), device.getLastSeenAt());
    }

    @Test
    void shouldTruncateUserAgentLongerThanLimit() {
        Device device = new Device(new User(), JKT, "x".repeat(400));

        assertEquals(Device.USER_AGENT_MAX_LENGTH, device.getUserAgent().length());
    }

    @Test
    void shouldKeepUserAgentAtLimitAndAcceptNull() {
        String atLimit = "x".repeat(Device.USER_AGENT_MAX_LENGTH);

        assertEquals(atLimit, new Device(new User(), JKT, atLimit).getUserAgent());
        assertNull(new Device(new User(), JKT, null).getUserAgent());
    }

    @Test
    void shouldUpdateLastSeenWithoutChangingCreation() {
        Device device = new Device(new User(), JKT, null);
        Instant createdAt = device.getCreatedAt();
        Instant later = createdAt.plusSeconds(60);

        device.markSeen(later);

        assertEquals(later, device.getLastSeenAt());
        assertEquals(createdAt, device.getCreatedAt());
    }
}
