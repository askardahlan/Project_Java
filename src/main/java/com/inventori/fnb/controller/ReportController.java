package com.inventori.fnb.controller;
import com.inventori.fnb.dto.IncomingGoodsReportRow;
import com.inventori.fnb.dto.ExpiringItemView;
import com.inventori.fnb.dto.ItemResponse;
import com.inventori.fnb.service.ReportExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.time.LocalDate;
import java.util.List;
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE','PURCHASING')")
@Tag(name = "Laporan", description = "Data laporan dan ekspor CSV/PDF")
public class ReportController {
    private final ReportExportService service;
    public ReportController(ReportExportService service) { this.service = service; }
    @GetMapping("/items") @Operation(summary = "Barang aktif untuk filter laporan")
    public List<ItemResponse> items() { return service.reportItems().stream().map(ItemResponse::from).toList(); }
    @GetMapping("/incoming") @Operation(summary = "Laporan barang masuk")
    public List<IncomingGoodsReportRow> incoming(@RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate, @RequestParam(required = false) String itemSku,
            @RequestParam(required = false) Long supplierId) { return service.incomingGoods(startDate, endDate, itemSku, supplierId); }
    @GetMapping("/incoming.csv") @Operation(summary = "Unduh CSV barang masuk")
    public ResponseEntity<byte[]> incomingCsv(@RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate, @RequestParam(required = false) String itemSku,
            @RequestParam(required = false) Long supplierId) { return file(service.incomingGoodsCsv(startDate, endDate, itemSku, supplierId), "barang-masuk.csv", "text/csv"); }
    @GetMapping("/incoming.pdf") @Operation(summary = "Unduh PDF barang masuk")
    public ResponseEntity<byte[]> incomingPdf(@RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate, @RequestParam(required = false) String itemSku,
            @RequestParam(required = false) Long supplierId) { return file(service.incomingGoodsPdf(startDate, endDate, itemSku, supplierId), "barang-masuk.pdf", "application/pdf"); }
    @GetMapping("/best-sellers") @Operation(summary = "Laporan barang terlaris")
    public List<?> bestSellers(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) { return service.bestSellers(startDate, endDate); }
    @GetMapping("/best-sellers.csv") @Operation(summary = "Unduh CSV barang terlaris")
    public ResponseEntity<byte[]> bestSellerCsv(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) { return file(service.bestSellerCsv(startDate, endDate), "barang-terlaris.csv", "text/csv"); }
    @GetMapping("/best-sellers.pdf") @Operation(summary = "Unduh PDF barang terlaris")
    public ResponseEntity<byte[]> bestSellerPdf(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) { return file(service.bestSellerPdf(startDate, endDate), "barang-terlaris.pdf", "application/pdf"); }
    @GetMapping("/expiring-items") @Operation(summary = "Daftar barang mendekati tanggal kedaluwarsa")
    public List<ExpiringItemView> expiring(@RequestParam(defaultValue = "7") int days) { return service.expiringItems(days).stream().map(ExpiringItemView::from).toList(); }
    @GetMapping("/expiring-items.csv") @Operation(summary = "Unduh CSV barang mendekati kedaluwarsa")
    public ResponseEntity<byte[]> expiringCsv(@RequestParam(defaultValue = "7") int days) { return file(service.expiringCsv(days), "barang-kedaluwarsa.csv", "text/csv"); }
    @GetMapping("/expiring-items.pdf") @Operation(summary = "Unduh PDF barang mendekati kedaluwarsa")
    public ResponseEntity<byte[]> expiringPdf(@RequestParam(defaultValue = "7") int days) { return file(service.expiringPdf(days), "barang-kedaluwarsa.pdf", "application/pdf"); }
    @GetMapping("/stock-movements.csv") @Operation(summary = "Unduh CSV mutasi stok")
    public ResponseEntity<byte[]> movementsCsv() { return file(service.stockMovementCsv(), "mutasi-stok.csv", "text/csv"); }
    @GetMapping("/stock-movements.pdf") @Operation(summary = "Unduh PDF mutasi stok")
    public ResponseEntity<byte[]> movementsPdf() { return file(service.stockMovementPdf(), "mutasi-stok.pdf", "application/pdf"); }
    private ResponseEntity<byte[]> file(byte[] content, String name, String type) {
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(type))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"").body(content);
    }
}
