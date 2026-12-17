package com.inventori.fnb.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "password_reset_tokens", uniqueConstraints = {
        @UniqueConstraint(name = "uq_password_reset_user", columnNames = "user_id"),
        @UniqueConstraint(name = "uq_password_reset_hash", columnNames = "token_hash")
})
public class PasswordResetToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "used_at")
    private Instant usedAt;

    protected PasswordResetToken() {}
    public PasswordResetToken(User user, String tokenHash, Instant createdAt, Instant expiresAt) {
        this.user = user;
        issue(tokenHash, createdAt, expiresAt);
    }
    public void issue(String tokenHash, Instant createdAt, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.usedAt = null;
    }
    public boolean isUsableAt(Instant instant) { return usedAt == null && expiresAt.isAfter(instant); }
    public void markUsed(Instant instant) { this.usedAt = instant; }
    public void invalidate(Instant instant) { this.usedAt = instant; this.expiresAt = instant; }
    public User getUser() { return user; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUsedAt() { return usedAt; }
}
