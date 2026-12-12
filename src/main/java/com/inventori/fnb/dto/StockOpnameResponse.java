package com.inventori.fnb.dto;

import com.inventori.fnb.entity.StockOpname;
import java.math.BigDecimal;

public record StockOpnameResponse(Long id, String itemId, BigDecimal bookQty, BigDecimal physicalQty,
                                  BigDecimal variance, String status) {
    public static StockOpnameResponse from(StockOpname opname) {
        return new StockOpnameResponse(opname.getId(), opname.getItem().getId(), opname.getBookQty(),
                opname.getPhysicalQty(), opname.getVariance(), opname.getStatus().name());
    }
}
