package com.inventori.fnb.service;

import com.inventori.fnb.entity.StockMovement;
import com.inventori.fnb.entity.CashierTransaction;
import com.inventori.fnb.repository.CashierTransactionRepository;
import com.inventori.fnb.repository.MenuPackageRepository;
import com.inventori.fnb.repository.StockMovementRepository;
import com.inventori.fnb.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class PackageOrderService {
    private final InventoryService inventoryService;
    private final MenuPackageRepository packages;
    private final CashierTransactionRepository transactions;
    private final StockMovementRepository movements;
    public PackageOrderService(InventoryService inventoryService, MenuPackageRepository packages,
                               CashierTransactionRepository transactions, StockMovementRepository movements) {
        this.inventoryService = inventoryService;
        this.packages = packages;
        this.transactions = transactions;
        this.movements = movements;
    }

    @Transactional(rollbackFor = Exception.class)
    public CashierTransaction processOrder(Long packageId, BigDecimal portions, String nomorStruk, String noMeja) {
        var menu = packages.findByIdWithComponents(packageId)
                .filter(p -> p.isActive() && !p.getComponents().isEmpty())
                .orElseThrow(() -> new ResourceNotFoundException("Menu Resep tidak ditemukan atau tidak aktif."));
        if (portions == null || portions.signum() <= 0) throw new IllegalArgumentException("Jumlah porsi harus lebih dari nol.");
        if (nomorStruk == null || nomorStruk.isBlank() || nomorStruk.length() > 80) throw new IllegalArgumentException("Nomor struk wajib diisi, maksimal 80 karakter.");
        if (noMeja == null || noMeja.isBlank() || noMeja.length() > 40) throw new IllegalArgumentException("No_meja wajib diisi, maksimal 40 karakter.");
        CashierTransaction transaction = transactions.saveAndFlush(
                new CashierTransaction(menu, nomorStruk.trim(), noMeja.trim(), portions));
        List<StockMovement> rows = inventoryService.consumeRecipe(packageId, portions, nomorStruk.trim());
        rows.forEach(transaction::addMovement);
        movements.saveAll(rows);
        return transaction;
    }

    @Transactional(readOnly = true)
    public List<CashierTransaction> history() { return transactions.findAllByOrderByCreatedAtDesc(); }
}
