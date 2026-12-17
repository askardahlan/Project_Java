package com.inventori.fnb.service;

import com.inventori.fnb.entity.PasswordResetToken;
import com.inventori.fnb.entity.User;
import com.inventori.fnb.repository.PasswordResetTokenRepository;
import com.inventori.fnb.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {
    @Mock UserRepository users;
    @Mock PasswordResetTokenRepository tokens;
    @Mock PasswordEncoder encoder;
    @Mock ResendEmailService resend;

    @Test
    void resetCodeIsEmailedHashedAndUsableOnlyOnce() throws Exception {
        User user = mock(User.class);
        when(user.getId()).thenReturn(8L);
        when(user.getEmail()).thenReturn("owner@example.com");
        when(user.isEnabled()).thenReturn(true);
        when(users.findByEmailIgnoreCase("owner@example.com")).thenReturn(Optional.of(user));
        when(tokens.findByUser_Id(8L)).thenReturn(Optional.empty());
        when(tokens.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(encoder.encode("NewPass123!")).thenReturn("encoded-password");
        PasswordResetService service = new PasswordResetService(users, tokens, encoder, resend);

        service.requestReset("owner@example.com");

        ArgumentCaptor<String> html = ArgumentCaptor.forClass(String.class);
        verify(resend).send(eq("owner@example.com"), contains("reset password"), html.capture());
        String rawToken = html.getValue().replaceAll("(?s).*<p style='font-size:20px;font-weight:bold;letter-spacing:2px'>([^<]+)</p>.*", "$1");
        assertNotEquals(html.getValue(), rawToken);
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokens).saveAndFlush(tokenCaptor.capture());
        when(tokens.findByUser_Id(8L)).thenReturn(Optional.of(tokenCaptor.getValue()));
        service.requestReset("owner@example.com");
        verify(resend, times(1)).send(eq("owner@example.com"), contains("reset password"), anyString());
        when(tokens.findByTokenHash(hash)).thenReturn(Optional.of(tokenCaptor.getValue()));

        service.resetPassword(rawToken, "NewPass123!");

        verify(user).updatePasswordHash("encoded-password");
        assertNotNull(tokenCaptor.getValue().getUsedAt());
        assertThrows(IllegalArgumentException.class, () -> service.resetPassword("wrong-token", "NewPass123!"));
    }

    @Test
    void doesNotSendResetEmailForUnknownAddress() {
        when(users.findByEmailIgnoreCase("unknown@example.com")).thenReturn(Optional.empty());
        PasswordResetService service = new PasswordResetService(users, tokens, encoder, resend);

        service.requestReset("unknown@example.com");

        verifyNoInteractions(tokens, resend);
    }
}
