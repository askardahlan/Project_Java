package com.inventori.fnb.service;

import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ResendEmailService {
    private final String apiKey;
    private final String from;

    public ResendEmailService(@Value("${resend.api-key:}") String apiKey,
                              @Value("${resend.from:onboarding@resend.dev}") String from) {
        this.apiKey = apiKey;
        this.from = from;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank() && from != null && !from.isBlank();
    }

    public void send(String to, String subject, String html) {
        if (!isConfigured()) throw new IllegalStateException("Resend belum dikonfigurasi. Isi RESEND_API_KEY dan RESEND_FROM.");
        if (to == null || to.isBlank() || !to.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Alamat email penerima tidak valid.");
        }
        CreateEmailOptions options = CreateEmailOptions.builder().from(from).to(to).subject(subject).html(html).build();
        try {
            CreateEmailResponse response = new Resend(apiKey).emails().send(options);
            if (response == null || response.getId() == null || response.getId().isBlank()) {
                throw new IllegalStateException("Resend tidak mengonfirmasi pengiriman email.");
            }
        } catch (ResendException exception) {
            throw new IllegalStateException("Resend gagal mengirim email: " + exception.getMessage(), exception);
        }
    }
}
