package com.inventori.fnb.controller;
import com.inventori.fnb.dto.*;
import com.inventori.fnb.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
@RestController
@RequestMapping("/api/inventory")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE','PURCHASING','CASHIER')")
@Tag(name = "Persediaan", description = "Penerimaan, pengeluaran, dan penyesuaian stok")
public class InventoryController {
    private final InventoryService inventory;
    public InventoryController(InventoryService inventory) { this.inventory = inventory; }
    @PostMapping("/receipts") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE','PURCHASING')") @Operation(summary = "Catat barang masuk")
    public MovementResponse receive(@Valid @RequestBody StockReceiptRequest r) { return MovementResponse.from(inventory.receive(r.itemId(), r.supplierId(), r.quantity(), r.purchasePrice(), r.expiredDate(), r.reference(), r.referenceDocumentPath())); }
    @PostMapping("/issues/{itemId}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE','CASHIER')") @Operation(summary = "Catat barang keluar manual")
    public List<MovementResponse> issue(@PathVariable String itemId, @Valid @RequestBody IssueRequest r) { return inventory.issueManual(itemId, r.quantity(), r.nomorStruk(), r.noMeja()).stream().map(MovementResponse::from).toList(); }
    @PostMapping("/adjustments/{itemId}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE')") @Operation(summary = "Sesuaikan stok berdasarkan selisih")
    public List<MovementResponse> adjust(@PathVariable String itemId, @Valid @RequestBody AdjustmentRequest r) { return inventory.adjustStock(itemId, r.delta(), r.reason(), r.reference()).stream().map(MovementResponse::from).toList(); }
}
