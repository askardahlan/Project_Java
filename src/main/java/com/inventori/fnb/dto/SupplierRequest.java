package com.inventori.fnb.dto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public record SupplierRequest(@NotBlank String name, String contactName,
                              @Pattern(regexp = "^$|^[0-9]{1,15}$", message = "Telepon hanya menerima angka, maksimal 15 digit") String phone,
                              @NotBlank @Pattern(regexp = "(?i)^[A-Z0-9._%+-]+@gmail\\.com$", message = "Email harus menggunakan @gmail.com") String email,
                              @Min(0) int leadTimeDays) {}
