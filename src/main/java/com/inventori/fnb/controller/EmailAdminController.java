package com.inventori.fnb.controller;

import com.inventori.fnb.service.LowStockEmailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/email")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class EmailAdminController {
    private final LowStockEmailService email;
    public EmailAdminController(LowStockEmailService email) { this.email = email; }

    @PostMapping("/test")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendTest(@Valid @RequestBody TestEmailRequest request) {
        email.sendTestEmail(request.to());
    }

    @PostMapping("/low-stock")
    public LowStockDispatchResponse sendLowStockSummary() {
        int itemCount = email.sendAllLowStockWarnings();
        return new LowStockDispatchResponse(itemCount,
                itemCount == 0 ? "Tidak ada barang pada atau di bawah stok minimum." : "Ringkasan alert stok kritis dikirim.");
    }

    public record TestEmailRequest(@NotBlank @Email @Size(max = 160) String to) {}
    public record LowStockDispatchResponse(int itemCount, String message) {}
}
