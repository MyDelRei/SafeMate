package com.aub.smd.auth.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.aub.smd.auth.dto.ClientInfo;

/**
 * One login session ({@code bo_session}, Flyway V2), kept as history after it ends.
 * <p>
 * Rules: the id is SMD's own UUID, never the cookie value.
 */
@Entity
@Table(name = "bo_session")
public class BoSessionEntity {

    public enum EndReason {
        LOGOUT,
        EXPIRED,
        REVOKED
    }

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "ip_address", nullable = false, length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @Column(name = "login_at", nullable = false)
    private Instant loginAt;

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "end_reason", length = 20)
    private EndReason endReason;

    protected BoSessionEntity() {
        // JPA
    }

    public static BoSessionEntity start(Long userId, ClientInfo client, Instant now) {
        BoSessionEntity s = new BoSessionEntity();
        s.id = UUID.randomUUID();
        s.userId = userId;
        s.ipAddress = client.ip();
        s.userAgent = client.userAgent();
        s.loginAt = now;
        s.lastSeenAt = now;
        return s;
    }

    public boolean isOpen() {
        return endedAt == null;
    }

    public void end(EndReason reason, Instant now) {
        if (endedAt == null) {
            endedAt = now;
            endReason = reason;
        }
    }

    public UUID getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public Instant getLoginAt() {
        return loginAt;
    }

    public Instant getLastSeenAt() {
        return lastSeenAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public EndReason getEndReason() {
        return endReason;
    }
}
