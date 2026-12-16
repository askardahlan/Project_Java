package com.inventori.fnb.dto;
import jakarta.validation.constraints.NotBlank;
public record StockOpnameDecisionRequest(@NotBlank String decidedBy) {}
