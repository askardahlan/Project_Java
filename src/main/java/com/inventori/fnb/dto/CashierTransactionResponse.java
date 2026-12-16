package com.inventori.fnb.dto;

import com.inventori.fnb.entity.CashierTransaction;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CashierTransactionResponse(Long id, Long menuPaketId, String menuName, String nomorStruk,
                                         String noMeja, BigDecimal portions, Instant createdAt,
                                         List<MovementResponse> movements) {
    public static CashierTransactionResponse from(CashierTransaction tx) {
        return new CashierTransactionResponse(tx.getId(), tx.getMenuPackage().getId(), tx.getMenuName(),
                tx.getNomorStruk(), tx.getNoMeja(), tx.getPortions(), tx.getCreatedAt(),
                tx.getMovements().stream().map(MovementResponse::from).toList());
    }
}
