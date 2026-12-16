package com.inventori.fnb.dto;

import com.inventori.fnb.entity.ItemBatch;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record ExpiringItemView(String sku, String itemName, BigDecimal remainingQty, String baseUnit,
                               LocalDate expiredDate, Long daysRemaining, String supplierName, String status) {
    public static ExpiringItemView from(ItemBatch stock) {
        Long days = stock.getExpiredDate() == null ? null : ChronoUnit.DAYS.between(LocalDate.now(), stock.getExpiredDate());
        String status = days == null ? "AMAN" : days < 0 ? "EXPIRED" : days <= 7 ? "WARNING" : "AMAN";
        return new ExpiringItemView(stock.getItem().getSku(), stock.getItem().getName(), stock.getRemainingQty(),
                stock.getItem().getBaseUnit(), stock.getExpiredDate(), days,
                stock.getSupplier() == null ? "-" : stock.getSupplier().getName(), status);
    }
}
