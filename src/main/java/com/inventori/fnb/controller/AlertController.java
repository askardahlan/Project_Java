package com.inventori.fnb.controller;

import com.inventori.fnb.service.AlertInboxService;
import com.inventori.fnb.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE','PURCHASING','CASHIER')")
public class AlertController {
    private final AlertInboxService inbox;
    private final UserRepository users;

    public AlertController(AlertInboxService inbox, UserRepository users) {
        this.inbox = inbox;
        this.users = users;
    }

    @GetMapping
    public List<AlertInboxService.AlertView> active(Principal principal) {
        return inbox.activeForUser(userId(principal));
    }

    @GetMapping("/unread-count")
    public long unreadCount(Principal principal) {
        return inbox.unreadCount(userId(principal));
    }

    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable Long id, Principal principal) {
        inbox.markRead(id, userId(principal));
    }

    @PostMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllRead(Principal principal) {
        inbox.markAllRead(userId(principal));
    }

    @DeleteMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markUnread(@PathVariable Long id, Principal principal) {
        inbox.markUnread(id, userId(principal));
    }

    private Long userId(Principal principal) {
        return users.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Pengguna autentikasi tidak ditemukan."))
                .getId();
    }
}
