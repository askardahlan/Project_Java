package com.inventori.fnb.service;

import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.User;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class LowStockEmailService {
    private static final Set<String> INVENTORY_ROLES = Set.of(
            "ROLE_SUPER_ADMIN", "ROLE_OPERATIONAL_MANAGER", "ROLE_HEAD_WAREHOUSE", "ROLE_PURCHASING");
    private final ItemRepository items;
    private final UserRepository users;
    private final ResendEmailService resend;
    private final String fallbackRecipient;

    public LowStockEmailService(ItemRepository items, UserRepository users, ResendEmailService resend,
                                @Value("${resend.to:}") String fallbackRecipient) {
        this.items = items;
        this.users = users;
        this.resend = resend;
        this.fallbackRecipient = fallbackRecipient;
    }

    public boolean isConfigured() { return resend.isConfigured(); }

    public void sendLowStockWarning(String itemSku) {
        Item item = items.findById(itemSku).orElseThrow(() -> new IllegalArgumentException("Barang tidak ditemukan."));
        if (item.getCurrentStock().compareTo(item.getMinimumStock()) > 0) {
            throw new IllegalStateException("Stok barang sudah tidak berada di bawah batas minimum.");
        }
        sendToRecipients("Peringatan stok kritis: " + item.getName(), summaryHtml(List.of(item)), item.getSku());
    }

    public int sendAllLowStockWarnings() {
        List<Item> lowStockItems = items.findAllWithLowStock();
        if (lowStockItems.isEmpty()) return 0;
        sendToRecipients("Peringatan stok kritis: " + lowStockItems.size() + " barang",
                summaryHtml(lowStockItems), "ringkasan");
        return lowStockItems.size();
    }

    public void sendTestEmail(String recipient) {
        resend.send(recipient, "Uji koneksi email Inventory F&B",
                "<div style='font-family:Arial,sans-serif'><h2>Koneksi email aktif</h2>Resend siap mengirim alert inventaris dan tautan pemulihan akun.</div>");
    }

    private void sendToRecipients(String subject, String html, String reference) {
        if (!resend.isConfigured()) throw new IllegalStateException("Resend belum dikonfigurasi. Isi RESEND_API_KEY dan RESEND_FROM.");
        List<String> recipients = new ArrayList<>();
        for (User user : users.findAllByOrderByUsernameAsc()) {
            if (user.isEnabled() && user.getEmail() != null && !user.getEmail().isBlank()
                    && user.getRoles().stream().anyMatch(role -> INVENTORY_ROLES.contains(role.getName()))) {
                recipients.add(user.getEmail().trim());
            }
        }
        if (recipients.isEmpty() && fallbackRecipient != null && !fallbackRecipient.isBlank()) {
            recipients.add(fallbackRecipient.trim());
        }
        Set<String> uniqueRecipients = new LinkedHashSet<>();
        recipients.forEach(address -> uniqueRecipients.add(address.toLowerCase(Locale.ROOT)));
        if (uniqueRecipients.isEmpty()) throw new IllegalStateException("Belum ada email pengguna inventory atau RESEND_TO sebagai penerima cadangan.");

        RuntimeException failure = null;
        for (String recipient : uniqueRecipients) {
            try {
                resend.send(recipient, subject, html);
            } catch (RuntimeException exception) {
                if (failure == null) failure = new IllegalStateException("Sebagian email alert stok gagal dikirim.");
                failure.addSuppressed(exception);
            }
        }
        if (failure != null) throw failure;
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
        return "<div style=\"font-family:Arial,sans-serif;color:#17221c\"><h2 style=\"color:#113D2E\">Peringatan Stok Kritis</h2>"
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
