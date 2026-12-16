package com.inventori.fnb.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PackageOrderRequest(@NotNull Long menuPaketId,
                                  @NotNull @DecimalMin("0.0001") BigDecimal portions,
                                  @NotBlank @Size(max = 40) String noMeja) {}
