package com.inventori.fnb.controller;

import com.inventori.fnb.dto.CashierTransactionResponse;
import com.inventori.fnb.dto.PackageOrderRequest;
import com.inventori.fnb.service.MenuPackageService;
import com.inventori.fnb.service.PackageOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/api/cashier")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE','CASHIER')")
@Tag(name = "Kasir", description = "Transaksi berdasarkan Menu Resep")
public class CashierController {
    private final MenuPackageService menus;
    private final PackageOrderService orders;
    public CashierController(MenuPackageService menus, PackageOrderService orders) {
        this.menus = menus;
        this.orders = orders;
    }
    @GetMapping("/menus") @Operation(summary = "Daftar Menu Resep aktif untuk Kasir")
    public List<MenuOption> menus() {
        return menus.activePackages().stream().map(p -> new MenuOption(p.getId(), p.getName())).toList();
    }
    @GetMapping("/transactions") @Operation(summary = "Riwayat transaksi Kasir")
    public List<CashierTransactionResponse> history() {
        return orders.history().stream().map(CashierTransactionResponse::from).toList();
    }
    @PostMapping("/transactions") @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Simpan transaksi dan kurangi stok bahan")
    public CashierTransactionResponse create(@Valid @RequestBody PackageOrderRequest request) {
        return CashierTransactionResponse.from(orders.processOrder(request.menuPaketId(), request.portions(),
                request.noMeja()));
    }
    public record MenuOption(Long menuPaketId, String namaMenu) {}
}
