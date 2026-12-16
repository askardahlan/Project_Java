package com.inventori.fnb.service;

import com.inventori.fnb.entity.Item;
import com.inventori.fnb.repository.ItemRepository;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class LowStockEmailService {
    private static final Logger log = LoggerFactory.getLogger(LowStockEmailService.class);
    private final ItemRepository items;
    private final String apiKey;
    private final String from;
    private final String recipient;

    public LowStockEmailService(ItemRepository items,
                                @Value("${resend.api-key:}") String apiKey,
                                @Value("${resend.from:onboarding@resend.dev}") String from,
                                @Value("${resend.to:}") String recipient) {
        this.items = items;
        this.apiKey = apiKey;
        this.from = from;
        this.recipient = recipient;
    }

    public void sendLowStockWarning(String itemId) {
        if (apiKey == null || apiKey.isBlank()) throw new IllegalStateException("Konfigurasi email belum tersedia.");
        if (from == null || from.isBlank()) throw new IllegalStateException("Alamat pengirim email belum dikonfigurasi.");
        if (recipient == null || recipient.isBlank()) throw new IllegalStateException("Penerima email belum dikonfigurasi.");

        Item item = items.findById(itemId).orElseThrow(() -> new IllegalArgumentException("Barang tidak ditemukan."));
        if (item.getCurrentStock().compareTo(item.getMinimumStock()) > 0) {
            throw new IllegalStateException("Stok barang sudah tidak berada di bawah batas minimum.");
        }

        sendEmail("Peringatan stok menipis: " + item.getName(), summaryHtml(List.of(item)), item.getSku());
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank() && from != null && !from.isBlank()
                && recipient != null && !recipient.isBlank();
    }

    public int sendAllLowStockWarnings() {
        List<Item> lowStockItems = items.findAllWithLowStock();
        if (lowStockItems.isEmpty()) {
            log.info("Pemeriksaan email stok rendah selesai: tidak ada barang dengan stok <= batas minimum.");
            return 0;
        }
        sendEmail("Peringatan stok menipis: " + lowStockItems.size() + " barang", summaryHtml(lowStockItems), "ringkasan");
        log.info("Satu email ringkasan stok rendah terkirim melalui Resend untuk {} barang.", lowStockItems.size());
        return lowStockItems.size();
    }

    private void sendEmail(String subject, String html, String reference) {
        if (apiKey == null || apiKey.isBlank()) throw new IllegalStateException("Konfigurasi email belum tersedia.");
        if (from == null || from.isBlank()) throw new IllegalStateException("Alamat pengirim email belum dikonfigurasi.");
        if (recipient == null || recipient.isBlank()) throw new IllegalStateException("Penerima email belum dikonfigurasi.");
        CreateEmailOptions options = CreateEmailOptions.builder().from(from).to(recipient).subject(subject).html(html).build();
        try {
            CreateEmailResponse response = new Resend(apiKey).emails().send(options);
            if (response == null || response.getId() == null || response.getId().isBlank()) {
                log.error("Resend tidak mengembalikan ID pengiriman untuk {}.", reference);
                throw new IllegalStateException("Resend tidak mengonfirmasi pengiriman email.");
            }
        } catch (ResendException exception) {
            log.error("Resend menolak email stok rendah untuk {}: {}", reference, exception.getMessage(), exception);
            throw new IllegalStateException("Resend gagal: " + exception.getMessage(), exception);
        }
    }

    private String summaryHtml(List<Item> lowStockItems) {
        StringBuilder rows = new StringBuilder();
        for (Item item : lowStockItems) {
            String unit = escapeHtml(item.getBaseUnit());
            rows.append("<tr><td style=\"padding:8px;border:1px solid #dbe3dd\">").append(escapeHtml(item.getSku()))
                    .append("</td><td style=\"padding:8px;border:1px solid #dbe3dd\">").append(escapeHtml(item.getName()))
                    .append("</td><td style=\"padding:8px;border:1px solid #dbe3dd\">").append(item.getCurrentStock())
                    .append(" ").append(unit).append("</td><td style=\"padding:8px;border:1px solid #dbe3dd\">")
                    .append(item.getMinimumStock()).append(" ").append(unit).append("</td></tr>");
        }
        return "<div style=\"font-family:Arial,sans-serif;color:#17221c\"><h2 style=\"color:#113D2E\">Peringatan Stok Menipis</h2>"
                + "<p>Barang berikut mencapai atau berada di bawah batas minimum:</p><table style=\"border-collapse:collapse;width:100%\"><thead><tr>"
                + "<th align=\"left\" style=\"padding:8px;border:1px solid #dbe3dd\">SKU</th><th align=\"left\" style=\"padding:8px;border:1px solid #dbe3dd\">Nama barang</th>"
                + "<th align=\"left\" style=\"padding:8px;border:1px solid #dbe3dd\">Stok saat ini</th>"
                + "<th align=\"left\" style=\"padding:8px;border:1px solid #dbe3dd\">Batas minimum</th></tr></thead><tbody>" + rows
                + "</tbody></table><p>Mohon tinjau kebutuhan pengadaan atau pemakaian stok.</p></div>";
    }

    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
