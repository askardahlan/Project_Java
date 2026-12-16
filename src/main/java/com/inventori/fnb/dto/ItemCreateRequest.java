package com.inventori.fnb.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import com.inventori.fnb.entity.Item;
import java.math.BigDecimal;

public record ItemCreateRequest(@NotBlank String sku, @NotBlank String name, @NotNull Item.Category category,
                                @NotBlank String baseUnit, @DecimalMin("0.0") BigDecimal minimumStock, boolean perishable,
                                @DecimalMin("0.0") BigDecimal unitPrice) {}
