package com.inventori.fnb.controller;

import com.inventori.fnb.service.ReportExportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@Controller
@RequestMapping("/reports")
public class ReportWebController {
    private final ReportExportService reports;
    public ReportWebController(ReportExportService reports) { this.reports = reports; }

    @GetMapping("/best-sellers")
    public String bestSellers(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                              Model model) {
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        LocalDate start = startDate == null ? end.minusDays(30) : startDate;
        model.addAttribute("startDate", start); model.addAttribute("endDate", end);
        model.addAttribute("rows", reports.bestSellers(start, end));
        return "reports/best-sellers";
    }

    @GetMapping("/expiring")
    public String expiring(@RequestParam(defaultValue = "7") int days, Model model) {
        model.addAttribute("days", days); model.addAttribute("rows", reports.expiringBatches(days));
        return "reports/expiring";
    }

    @GetMapping("/incoming")
    public String incoming(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                           @RequestParam(required = false) String itemSku,
                           @RequestParam(required = false) Long supplierId, Model model) {
        LocalDate today = LocalDate.now();
        LocalDate start = startDate == null ? LocalDate.of(today.getYear(), 1, 1) : startDate;
        LocalDate end = endDate == null ? today : endDate;
        model.addAttribute("startDate", start);
        model.addAttribute("endDate", end);
        model.addAttribute("itemSku", itemSku);
        model.addAttribute("supplierId", supplierId);
        model.addAttribute("items", reports.reportItems());
        model.addAttribute("suppliers", reports.reportSuppliers());
        model.addAttribute("rows", reports.incomingGoods(start, end, itemSku, supplierId));
        return "reports/incoming-goods";
    }

    @GetMapping(value = "/incoming.csv", produces = "text/csv")
    public ResponseEntity<byte[]> incomingCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String itemSku,
            @RequestParam(required = false) Long supplierId) {
        return download(reports.incomingGoodsCsv(startDate, endDate, itemSku, supplierId),
                "laporan-barang-masuk.csv", new MediaType("text", "csv"));
    }

    @GetMapping(value = "/incoming.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> incomingPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String itemSku,
            @RequestParam(required = false) Long supplierId) {
        LocalDate today = LocalDate.now();
        LocalDate start = startDate == null ? LocalDate.of(today.getYear(), 1, 1) : startDate;
        LocalDate end = endDate == null ? today : endDate;
        return download(reports.incomingGoodsPdf(start, end, itemSku, supplierId),
                "laporan-barang-masuk.pdf", MediaType.APPLICATION_PDF);
    }

    @GetMapping(value = "/best-sellers.csv", produces = "text/csv")
    public ResponseEntity<byte[]> bestSellerCsv(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return download(reports.bestSellerCsv(startDate, endDate), "best-sellers.csv", new MediaType("text", "csv"));
    }

    @GetMapping(value = "/best-sellers.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> bestSellerPdf(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return download(reports.bestSellerPdf(startDate, endDate), "best-sellers.pdf", MediaType.APPLICATION_PDF);
    }

    @GetMapping(value = "/expiring.csv", produces = "text/csv")
    public ResponseEntity<byte[]> expiringCsv(@RequestParam(defaultValue = "7") int days) {
        return download(reports.expiringCsv(days), "expiring-batches.csv", new MediaType("text", "csv"));
    }

    @GetMapping(value = "/expiring.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> expiringPdf(@RequestParam(defaultValue = "7") int days) {
        return download(reports.expiringPdf(days), "expiring-batches.pdf", MediaType.APPLICATION_PDF);
    }

    private ResponseEntity<byte[]> download(byte[] bytes, String filename, MediaType type) {
        return ResponseEntity.ok().contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(bytes);
    }
}
