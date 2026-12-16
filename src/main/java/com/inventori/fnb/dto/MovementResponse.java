package com.inventori.fnb.dto;

import com.inventori.fnb.entity.StockMovement;
import java.math.BigDecimal;
import java.time.Instant;

public record MovementResponse(Long id, String itemId, String itemName,
                               StockMovement.Type type, BigDecimal quantity,
                               String reference, String reason, String nomorStruk, String noMeja, Instant createdAt) {
    public static MovementResponse from(StockMovement movement) {
        return new MovementResponse(movement.getId(), movement.getItem().getId(), movement.getItem().getName(),
                movement.getType(), movement.getQuantity(), movement.getReference(), movement.getReason(),
                movement.getNomorStruk(), movement.getNoMeja(), movement.getCreatedAt());
    }
}
