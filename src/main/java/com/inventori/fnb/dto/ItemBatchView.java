package com.inventori.fnb.dto;

import com.inventori.fnb.entity.ItemBatch;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;

public record ItemBatchView(String batchNumber, BigDecimal initialQty, BigDecimal remainingQty, String baseUnit,
                            LocalDate expiredDate, Long daysRemaining, String supplierName,
                            String referenceDocumentPath, String status) {
    public static ItemBatchView from(ItemBatch batch) {
        Long days = batch.getExpiredDate() == null ? null : ChronoUnit.DAYS.between(LocalDate.now(), batch.getExpiredDate());
        String status = batch.getRemainingQty().signum() == 0 ? "HABIS"
                : days == null ? "AMAN" : days < 0 ? "EXPIRED" : days <= 7 ? "WARNING" : "AMAN";
        return new ItemBatchView(batch.getBatchNumber(), batch.getInitialQty(), batch.getRemainingQty(), batch.getItem().getBaseUnit(),
                batch.getExpiredDate(), days, batch.getSupplier() == null ? "-" : batch.getSupplier().getName(),
                batch.getReferenceDocumentPath(), status);
    }
}
