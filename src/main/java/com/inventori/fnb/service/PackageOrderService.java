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
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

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
    public CashierTransaction processOrder(Long packageId, BigDecimal portions, String noMeja) {
        if (portions == null || portions.signum() <= 0) throw new IllegalArgumentException("Jumlah porsi harus lebih dari nol.");
        if (noMeja == null || noMeja.isBlank() || noMeja.length() > 40) throw new IllegalArgumentException("Nomor meja wajib diisi, maksimal 40 karakter.");
        var menu = packages.findByIdWithComponents(packageId)
                .filter(p -> p.isActive() && !p.getComponents().isEmpty())
                .orElseThrow(() -> new ResourceNotFoundException("Menu Resep tidak ditemukan atau tidak aktif."));
        CashierTransaction transaction = transactions.saveAndFlush(
                new CashierTransaction(menu, "PENDING", noMeja.trim(), portions));
        String receipt = "TRX-" + DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneId.of("Asia/Jakarta"))
                .format(transaction.getCreatedAt())
                + "-" + String.format("%08d", transaction.getId());
        transaction.assignNomorStruk(receipt);
        transactions.saveAndFlush(transaction);
        List<StockMovement> rows = inventoryService.consumeRecipe(packageId, portions, receipt);
        rows.forEach(transaction::addMovement);
        movements.saveAll(rows);
        return transaction;
    }

    /** Kept for callers compiled against the previous API; receipt numbers are now always assigned by the database-backed ID. */
    @Deprecated
    @Transactional(rollbackFor = Exception.class)
    public CashierTransaction processOrder(Long packageId, BigDecimal portions, String ignoredReceipt, String noMeja) {
        return processOrder(packageId, portions, noMeja);
    }

    @Transactional(readOnly = true)
    public List<CashierTransaction> history() { return transactions.findAllByOrderByCreatedAtDesc(); }
}
