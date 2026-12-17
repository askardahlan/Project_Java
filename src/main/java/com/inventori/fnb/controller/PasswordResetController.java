package com.inventori.fnb.controller;

import com.inventori.fnb.service.PasswordResetService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {
    private final PasswordResetService resets;
    public PasswordResetController(PasswordResetService resets) { this.resets = resets; }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ResetRequestResponse request(@Valid @RequestBody ForgotPasswordRequest request) {
        resets.requestReset(request.email());
        return new ResetRequestResponse("Jika email terdaftar dan layanan email aktif, kode reset akan dikirim.");
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset(@Valid @RequestBody ResetPasswordRequest request) {
        resets.resetPassword(request.token(), request.newPassword());
    }

    public record ForgotPasswordRequest(@NotBlank @Email @Size(max = 160) String email) {}
    public record ResetPasswordRequest(@NotBlank @Size(max = 200) String token,
                                       @NotBlank @Size(min = 8, max = 72) String newPassword) {}
    public record ResetRequestResponse(String message) {}
}
