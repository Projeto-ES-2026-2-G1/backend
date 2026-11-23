package com.projeto.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "devices")
public class Device {

    static final int USER_AGENT_MAX_LENGTH = 255;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 43)
    private String jkt;

    @Column(name = "user_agent", length = USER_AGENT_MAX_LENGTH)
    private String userAgent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    protected Device() {
    }

    public Device(User user, String jkt, String userAgent) {
        this.user = user;
        this.jkt = jkt;
        this.userAgent = truncate(userAgent);
        Instant now = Instant.now();
        this.createdAt = now;
        this.lastSeenAt = now;
    }

    public void markSeen(Instant seenAt) {
        this.lastSeenAt = seenAt;
    }

    private static String truncate(String value) {
        if (value == null || value.length() <= USER_AGENT_MAX_LENGTH) {
            return value;
        }
        return value.substring(0, USER_AGENT_MAX_LENGTH);
    }

    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getJkt() {
        return jkt;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastSeenAt() {
        return lastSeenAt;
    }
}
