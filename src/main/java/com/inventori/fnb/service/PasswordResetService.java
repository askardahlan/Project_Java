package com.inventori.fnb.service;

import com.inventori.fnb.entity.PasswordResetToken;
import com.inventori.fnb.repository.PasswordResetTokenRepository;
import com.inventori.fnb.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class PasswordResetService {
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(20);
    private static final Duration REQUEST_COOLDOWN = Duration.ofSeconds(60);
    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final ResendEmailService resend;
    private final SecureRandom random = new SecureRandom();

    public PasswordResetService(UserRepository users, PasswordResetTokenRepository tokens,
                                PasswordEncoder passwordEncoder, ResendEmailService resend) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.resend = resend;
    }

    @Transactional
    public void requestReset(String emailInput) {
        if (emailInput == null || emailInput.isBlank() || emailInput.length() > 160) return;
        var user = users.findByEmailIgnoreCase(emailInput.trim().toLowerCase(Locale.ROOT))
                .filter(account -> account.isEnabled() && account.getEmail() != null);
        if (user.isEmpty()) return;

        Instant now = Instant.now();
        PasswordResetToken token = tokens.findByUser_Id(user.get().getId()).orElse(null);
        if (token != null && token.getCreatedAt().isAfter(now.minus(REQUEST_COOLDOWN))) return;
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        String tokenHash = hash(rawToken);
        if (token == null) token = new PasswordResetToken(user.get(), tokenHash, now, now.plus(TOKEN_LIFETIME));
        else token.issue(tokenHash, now, now.plus(TOKEN_LIFETIME));
        token = tokens.saveAndFlush(token);

        String html = "<div style='font-family:Arial,sans-serif;color:#17221c'><h2>Reset password Inventory F&amp;B</h2>"
                + "<p>Gunakan kode sekali pakai berikut di jendela login aplikasi:</p><p style='font-size:20px;font-weight:bold;letter-spacing:2px'>"
                + rawToken + "</p><p>Kode berlaku selama 20 menit dan hanya dapat digunakan sekali. Jika Anda tidak meminta reset, abaikan email ini.</p></div>";
        try {
            resend.send(user.get().getEmail(), "Kode reset password Inventory F&B", html);
        } catch (RuntimeException exception) {
            token.invalidate(Instant.now());
            log.error("Email reset password gagal dikirim untuk akun {}.", user.get().getUsername(), exception);
        }
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isBlank() || rawToken.length() > 200) {
            throw new IllegalArgumentException("Kode reset tidak valid atau sudah kedaluwarsa.");
        }
        validatePassword(newPassword);
        PasswordResetToken token = tokens.findByTokenHash(hash(rawToken.trim()))
                .orElseThrow(() -> new IllegalArgumentException("Kode reset tidak valid atau sudah kedaluwarsa."));
        Instant now = Instant.now();
        if (!token.isUsableAt(now) || !token.getUser().isEnabled()) {
            throw new IllegalArgumentException("Kode reset tidak valid atau sudah kedaluwarsa.");
        }
        token.getUser().updatePasswordHash(passwordEncoder.encode(newPassword));
        token.markUsed(now);
        users.saveAndFlush(token.getUser());
        tokens.save(token);
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password harus minimal 8 karakter dan maksimal 72 byte.");
        }
    }

    private String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 tidak tersedia.", exception);
        }
    }
}
