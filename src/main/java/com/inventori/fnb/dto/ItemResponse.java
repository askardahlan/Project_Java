package com.inventori.fnb.dto;

import com.inventori.fnb.entity.Item;
import java.math.BigDecimal;

public record ItemResponse(String id, String sku, String name, String category, String baseUnit,
                           BigDecimal currentStock, BigDecimal minimumStock,
                           BigDecimal unitPrice, boolean perishable) {
    public static ItemResponse from(Item ingredient) {
        return new ItemResponse(ingredient.getId(), ingredient.getSku(), ingredient.getName(), ingredient.getCategory().name(),
                ingredient.getBaseUnit(),
                ingredient.getCurrentStock(), ingredient.getMinStock(), ingredient.getUnitPrice(), ingredient.isPerishable());
    }
}
