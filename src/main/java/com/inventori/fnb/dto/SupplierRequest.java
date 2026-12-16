package com.inventori.fnb.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
public record SupplierRequest(@NotBlank String name, String contactName, String phone, @NotBlank @Email String email, @Min(0) int leadTimeDays) {}
