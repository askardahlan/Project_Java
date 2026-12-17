package com.inventori.fnb.service;

import com.inventori.fnb.entity.AlertNotification;
import com.inventori.fnb.entity.AlertRead;
import com.inventori.fnb.exception.ResourceNotFoundException;
import com.inventori.fnb.repository.AlertNotificationRepository;
import com.inventori.fnb.repository.AlertReadRepository;
import com.inventori.fnb.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AlertInboxService {
    private final AlertNotificationRepository alerts;
    private final AlertReadRepository reads;
    private final UserRepository users;

    public AlertInboxService(AlertNotificationRepository alerts, AlertReadRepository reads, UserRepository users) {
        this.alerts = alerts;
        this.reads = reads;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<AlertView> activeForUser(Long userId) {
        Set<Long> readAlertIds = new HashSet<>();
        reads.findAllByUser_Id(userId).forEach(read -> readAlertIds.add(read.getAlert().getId()));
        return alerts.findByActiveTrue().stream()
                .map(alert -> new AlertView(alert.getId(), alert.getKind(), alert.getMessage(),
                        alert.getCreatedAt(), readAlertIds.contains(alert.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return activeForUser(userId).stream().filter(row -> !row.read()).count();
    }

    @Transactional
    public void markRead(Long alertId, Long userId) {
        AlertNotification alert = alerts.findById(alertId)
                .filter(AlertNotification::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Notifikasi aktif tidak ditemukan."));
        var user = users.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pengguna tidak ditemukan."));
        if (!reads.existsByAlert_IdAndUser_Id(alertId, userId)) {
            reads.save(new AlertRead(alert, user));
        }
    }

    @Transactional
    public void markAllRead(Long userId) {
        var user = users.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pengguna tidak ditemukan."));
        Set<Long> readAlertIds = new HashSet<>();
        reads.findAllByUser_Id(userId).forEach(read -> readAlertIds.add(read.getAlert().getId()));
        alerts.findByActiveTrue().stream()
                .filter(alert -> !readAlertIds.contains(alert.getId()))
                .forEach(alert -> reads.save(new AlertRead(alert, user)));
    }

    @Transactional
    public void markUnread(Long alertId, Long userId) {
        AlertRead read = reads.findAllByUser_Id(userId).stream()
                .filter(row -> row.getAlert().getId().equals(alertId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Status notifikasi belum dibaca."));
        reads.delete(read);
    }

    public record AlertView(Long id, AlertNotification.Kind kind, String message, Instant createdAt, boolean read) {}
}
