package com.inventori.fnb.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "alert_notification_reads", uniqueConstraints =
        @UniqueConstraint(name = "uq_alert_read_user", columnNames = {"alert_id", "user_id"}))
public class AlertRead {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "alert_id", nullable = false)
    private AlertNotification alert;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "read_at", nullable = false, updatable = false)
    private Instant readAt = Instant.now();

    protected AlertRead() {}

    public AlertRead(AlertNotification alert, User user) {
        this.alert = alert;
        this.user = user;
    }

    public Long getId() { return id; }
    public AlertNotification getAlert() { return alert; }
    public User getUser() { return user; }
    public Instant getReadAt() { return readAt; }
}
