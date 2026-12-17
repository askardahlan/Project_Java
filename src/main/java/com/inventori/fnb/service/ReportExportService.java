package com.inventori.fnb.service;

import com.inventori.fnb.entity.StockMovement;
import com.inventori.fnb.entity.ItemBatch;
import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.Supplier;
import com.inventori.fnb.dto.IncomingGoodsReportRow;
import com.inventori.fnb.repository.BestSellerProjection;
import com.inventori.fnb.repository.ItemBatchRepository;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.SupplierRepository;
import com.inventori.fnb.repository.StockMovementRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.opencsv.CSVWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ReportExportService {
    private final StockMovementRepository movements;
    private final ItemBatchRepository batches;
    private final ItemRepository items;
    private final SupplierRepository suppliers;
    public ReportExportService(StockMovementRepository movements, ItemBatchRepository batches,
                               ItemRepository items, SupplierRepository suppliers) {
        this.movements = movements;
        this.batches = batches;
        this.items = items;
        this.suppliers = suppliers;
    }

    @Transactional(readOnly = true)
    public List<Item> reportItems() { return items.findAllByActiveTrueOrderByNameAsc(); }

    @Transactional(readOnly = true)
    public List<Supplier> reportSuppliers() { return suppliers.findAllByActiveTrueOrderByNameAsc(); }

    @Transactional(readOnly = true)
    public List<IncomingGoodsReportRow> incomingGoods(LocalDate startDate, LocalDate endDate,
                                                       String itemSku, Long supplierId) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Rentang tanggal laporan tidak valid");
        }
        ZoneId zone = ZoneId.systemDefault();
        Instant start = startDate == null ? null : startDate.atStartOfDay(zone).toInstant();
        Instant end = endDate == null ? null : endDate.plusDays(1).atStartOfDay(zone).toInstant();
        String selectedSku = itemSku == null || itemSku.isBlank() ? null : itemSku;
        return movements.findIncomingGoods(StockMovement.Type.IN, start, end, selectedSku, supplierId)
                .stream().map(IncomingGoodsReportRow::from).toList();
    }

    @Transactional(readOnly = true)
    public byte[] incomingGoodsCsv(LocalDate startDate, LocalDate endDate, String itemSku, Long supplierId) {
        var rows = incomingGoods(startDate, endDate, itemSku, supplierId);
        return csv(new String[]{"sku", "nama_barang", "jumlah", "satuan", "supplier",
                        "harga_beli", "tanggal_kedaluwarsa", "tanggal_masuk"},
                rows.stream().map(row -> new String[]{row.sku(), row.itemName(),
                        row.quantity().toPlainString(), row.unit(), row.supplier(), row.purchasePrice().toPlainString(),
                        row.expiryDate(), row.entryDate()}).toList(), false);
    }

    @Transactional(readOnly = true)
    public byte[] incomingGoodsPdf(LocalDate startDate, LocalDate endDate, String itemSku, Long supplierId) {
        var rows = incomingGoods(startDate, endDate, itemSku, supplierId);
        String period = startDate == null || endDate == null
                ? "Periode Semua Tanggal"
                : "Periode " + formatPeriodDate(startDate) + " - " + formatPeriodDate(endDate);
        List<String[]> tableRows = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.get(i);
            tableRows.add(new String[]{
                    String.valueOf(i + 1), row.sku(), row.itemName(),
                    row.quantity().toPlainString(), row.unit()
            });
        }
        return pdf("BARANG TERJUAL", period,
                new String[]{"No", "SKU", "Nama Barang", "Total", "Satuan"},
                new float[]{1f, 2.2f, 4.5f, 1.8f, 1.5f},
                tableRows);
    }

    @Transactional(readOnly = true)
    public List<BestSellerProjection> bestSellers(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) throw new IllegalArgumentException("Rentang tanggal laporan tidak valid");
        ZoneId zone = ZoneId.systemDefault();
        Instant start = startDate.atStartOfDay(zone).toInstant();
        Instant end = endDate.plusDays(1).atStartOfDay(zone).toInstant();
        return movements.findBestSellers(start, end, List.of(StockMovement.Type.OUT_MANUAL, StockMovement.Type.OUT_PACKAGE_ORDER));
    }

    @Transactional(readOnly = true)
    public List<ItemBatch> expiringItems(int days) {
        if (!List.of(7, 14, 30).contains(days)) throw new IllegalArgumentException("Rentang hari harus 7, 14, atau 30");
        return batches.findByRemainingQtyGreaterThanAndExpiredDateLessThanEqualOrderByExpiredDateAscIdAsc(
                java.math.BigDecimal.ZERO, LocalDate.now().plusDays(days));
    }

    @Transactional(readOnly = true)
    public byte[] bestSellerCsv(LocalDate startDate, LocalDate endDate) {
        var rows = bestSellers(startDate, endDate);
        return csv(new String[]{"peringkat", "sku", "barang", "total_keluar", "satuan"}, rows.stream()
                .map(row -> new String[]{row.getSku(), row.getItemName(), row.getTotalQuantity().toPlainString(), row.getBaseUnit()}).toList(), true);
    }

    @Transactional(readOnly = true)
    public byte[] expiringCsv(int days) {
        var rows = expiringItems(days);
        return csv(new String[]{"sku", "barang", "sisa_stok", "satuan", "tanggal_kadaluarsa", "status"}, rows.stream()
                .map(batch -> new String[]{batch.getItem().getSku(), batch.getItem().getName(),
                        batch.getRemainingQty().toPlainString(), batch.getItem().getBaseUnit(), String.valueOf(batch.getExpiredDate()),
                        batch.getExpiredDate().isBefore(LocalDate.now()) ? "EXPIRED" : "EXPIRING"}).toList(), false);
    }

    @Transactional(readOnly = true)
    public byte[] bestSellerPdf(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Rentang tanggal laporan tidak valid");
        }
        ZoneId zone = ZoneId.systemDefault();
        Instant start = startDate.atStartOfDay(zone).toInstant();
        Instant end = endDate.plusDays(1).atStartOfDay(zone).toInstant();
        DateTimeFormatter tsFormat = DateTimeFormatter.ofPattern("dd MMM uuuu HH:mm", Locale.forLanguageTag("id-ID"));
        List<StockMovement> outMovements = movements.findAllByOrderByCreatedAtDesc().stream()
                .filter(m -> m.getType() == StockMovement.Type.OUT_MANUAL || m.getType() == StockMovement.Type.OUT_PACKAGE_ORDER)
                .filter(m -> !m.getCreatedAt().isBefore(start) && m.getCreatedAt().isBefore(end))
                .toList();
        List<String[]> tableRows = new ArrayList<>();
        for (int i = 0; i < outMovements.size(); i++) {
            StockMovement m = outMovements.get(i);
            String batchNo = m.getBatch() == null ? "-" : m.getBatch().getBatchNumber();
            String status = m.getReason() != null && !m.getReason().isBlank() ? m.getReason() : m.getType().name();
            tableRows.add(new String[]{
                    String.valueOf(i + 1), batchNo, m.getItem().getSku(), m.getItem().getName(),
                    tsFormat.format(m.getCreatedAt().atZone(zone)), status
            });
        }
        return pdf("BARANG TERPAKAI",
                "Periode " + formatPeriodDate(startDate) + " - " + formatPeriodDate(endDate),
                new String[]{"No", "Batch", "SKU", "Nama Barang", "Tanggal", "Status"},
                new float[]{0.8f, 2f, 2f, 3.5f, 2.5f, 2f},
                tableRows);
    }

    @Transactional(readOnly = true)
    public byte[] expiringPdf(int days) {
        var rows = expiringItems(days);
        LocalDate startDate = LocalDate.now();
        List<String[]> tableRows = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            ItemBatch batch = rows.get(i);
            tableRows.add(new String[]{
                    String.valueOf(i + 1),
                    batch.getBatchNumber(),
                    batch.getItem().getSku(),
                    batch.getItem().getName(),
                    batch.getRemainingQty().toPlainString(),
                    formatDate(batch.getExpiredDate()),
                    batch.getExpiredDate().isBefore(startDate) ? "EXPIRED" : "EXPIRING"
            });
        }
        return pdf("BARANG KADALUARSA",
                "Periode " + formatPeriodDate(startDate) + " - " + formatPeriodDate(startDate.plusDays(days)),
                new String[]{"No", "Batch", "SKU", "Nama Barang", "Sisa", "Expired", "Status"},
                new float[]{0.8f, 2f, 1.8f, 3.2f, 1.3f, 1.8f, 1.6f},
                tableRows);
    }

    private String formatPeriodDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd MMM uuuu", Locale.forLanguageTag("id-ID")));
    }

    private String formatDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private byte[] csv(String[] header, List<String[]> rows, boolean ranked) {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             CSVWriter writer = new CSVWriter(new OutputStreamWriter(bytes, StandardCharsets.UTF_8))) {
            writer.writeNext(header);
            for (int i = 0; i < rows.size(); i++) {
                String[] row = rows.get(i);
                String[] output = ranked ? new String[row.length + 1] : row.clone();
                if (ranked) {
                    output[0] = String.valueOf(i + 1);
                    System.arraycopy(row, 0, output, 1, row.length);
                }
                for (int col = 0; col < output.length; col++) output[col] = safeCsv(output[col]);
                writer.writeNext(output);
            }
            writer.flush(); return bytes.toByteArray();
        } catch (Exception exception) { throw new IllegalStateException("Gagal membuat CSV laporan", exception); }
    }

    private String safeCsv(String value) {
        if (value != null && !value.isEmpty() && "=+-@\t\r".indexOf(value.charAt(0)) >= 0) return "'" + value;
        return value == null ? "" : value;
    }

    private byte[] pdf(String subtitle, String periodLine, String[] headings, float[] widths, List<String[]> rows) {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, bytes);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 14, Font.BOLD, new Color(15, 23, 42));
            Font storeFont = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(11, 59, 36));
            Font subtitleFont = new Font(Font.HELVETICA, 10, Font.BOLD, new Color(30, 41, 59));
            Font periodFont = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(100, 116, 139));
            Font headerFont = new Font(Font.HELVETICA, 9, Font.BOLD, new Color(15, 23, 42));
            Font cellFont = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(30, 41, 59));

            addCenteredParagraph(document, "LAPORAN STOCK OPNAME", titleFont, 2f);
            addCenteredParagraph(document, "AYAM GORENG BASAH ALDI TAHER", storeFont, 2f);
            addCenteredParagraph(document, subtitle, subtitleFont, 2f);
            addCenteredParagraph(document, periodLine, periodFont, 14f);

            PdfPTable table = new PdfPTable(widths);
            table.setWidthPercentage(100);
            table.setHeaderRows(1);

            Color headerBg = new Color(241, 245, 249);
            Color borderColor = new Color(203, 213, 225);
            for (String heading : headings) {
                PdfPCell cell = new PdfPCell(new Phrase(heading, headerFont));
                cell.setBackgroundColor(headerBg);
                cell.setBorderColor(borderColor);
                cell.setBorderWidth(0.75f);
                cell.setPadding(6f);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                table.addCell(cell);
            }

            if (rows.isEmpty()) {
                PdfPCell empty = new PdfPCell(new Phrase("Tidak ada data pada periode ini.", periodFont));
                empty.setColspan(headings.length);
                empty.setBorderColor(borderColor);
                empty.setBorderWidth(0.5f);
                empty.setPadding(12f);
                empty.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(empty);
            } else {
                for (String[] row : rows) {
                    for (int i = 0; i < row.length; i++) {
                        PdfPCell cell = new PdfPCell(new Phrase(row[i] == null ? "" : row[i], cellFont));
                        cell.setBorderColor(borderColor);
                        cell.setBorderWidth(0.5f);
                        cell.setPadding(5f);
                        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                        cell.setHorizontalAlignment(i == 0 ? Element.ALIGN_CENTER : Element.ALIGN_LEFT);
                        table.addCell(cell);
                    }
                }
            }
            document.add(table);
            document.close();
            return bytes.toByteArray();
        } catch (Exception exception) { throw new IllegalStateException("Gagal membuat PDF laporan", exception); }
    }

    private void addCenteredParagraph(Document document, String text, Font font, float spacingAfter) throws com.lowagie.text.DocumentException {
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(spacingAfter);
        document.add(p);
    }

    @Transactional(readOnly = true)
    public byte[] stockMovementCsv() {
        List<StockMovement> rows = movements.findAllByOrderByCreatedAtDesc();
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             CSVWriter writer = new CSVWriter(new OutputStreamWriter(bytes, StandardCharsets.UTF_8))) {
            writer.writeNext(new String[]{"id", "sku", "item", "type", "quantity", "nomor_struk", "no_meja", "reference", "reason", "created_at"});
            for (StockMovement row : rows) writer.writeNext(new String[]{
                    String.valueOf(row.getId()), row.getItem().getSku(), row.getItem().getName(), row.getType().name(),
                    row.getQuantity().toPlainString(), row.getNomorStruk() == null ? "" : row.getNomorStruk(),
                    row.getNoMeja() == null ? "" : row.getNoMeja(), row.getReference() == null ? "" : row.getReference(),
                    row.getReason() == null ? "" : row.getReason(), row.getCreatedAt().toString()
            });
            writer.flush();
            return bytes.toByteArray();
        } catch (Exception exception) {
            throw new IllegalStateException("Gagal membuat CSV mutasi stok", exception);
        }
    }

    @Transactional(readOnly = true)
    public byte[] stockMovementPdf() {
        List<StockMovement> rows = movements.findAllByOrderByCreatedAtDesc();
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, bytes);
            document.open();
            document.add(new Paragraph("Laporan Mutasi Stok"));
            document.add(new Paragraph("Dibuat: " + Instant.now()));
            PdfPTable table = new PdfPTable(new float[]{1, 1, 3, 2, 2, 3});
            for (String heading : new String[]{"ID", "SKU", "Barang", "Jenis", "Qty", "Waktu"}) table.addCell(heading);
            for (StockMovement row : rows) {
                table.addCell(String.valueOf(row.getId()));
                table.addCell(row.getItem().getSku());
                table.addCell(row.getItem().getName());
                table.addCell(row.getType().name());
                table.addCell(row.getQuantity().toPlainString());
                table.addCell(row.getCreatedAt().toString());
            }
            document.add(table);
            document.close();
            return bytes.toByteArray();
        } catch (Exception exception) {
            throw new IllegalStateException("Gagal membuat PDF mutasi stok", exception);
        }
    }
}
