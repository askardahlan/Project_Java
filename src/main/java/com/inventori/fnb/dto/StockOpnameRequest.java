package com.inventori.fnb.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
public record StockOpnameRequest(@NotBlank String itemId, @NotNull BigDecimal physicalQty, @NotBlank String reason, String reference, @NotBlank String submittedBy) {}
