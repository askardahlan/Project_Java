package com.inventori.fnb.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record IssueRequest(@NotNull @DecimalMin("0.0001") BigDecimal quantity,
                           @NotBlank String nomorStruk, @NotBlank String noMeja) {}
