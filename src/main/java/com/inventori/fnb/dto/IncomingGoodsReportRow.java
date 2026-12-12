package com.inventori.fnb.dto;

import com.inventori.fnb.entity.StockMovement;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public record IncomingGoodsReportRow(String sku, String itemName, String batchNumber,
                                     BigDecimal quantity, String unit, String supplier,
                                     BigDecimal purchasePrice, String expiryDate, String entryDate) {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static IncomingGoodsReportRow from(StockMovement movement) {
        var batch = movement.getBatch();
        var supplier = batch.getSupplier();
        var zone = ZoneId.systemDefault();
        return new IncomingGoodsReportRow(movement.getItem().getSku(), movement.getItem().getName(),
                batch.getBatchNumber(), movement.getQuantity(), movement.getItem().getBaseUnit(),
                supplier == null ? "-" : supplier.getName(), batch.getPurchasePrice(),
                batch.getExpiredDate() == null ? "-" : batch.getExpiredDate().format(DATE),
                DATE_TIME.format(movement.getCreatedAt().atZone(zone)));
    }
}
