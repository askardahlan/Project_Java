package com.inventori.fnb.controller;
import com.inventori.fnb.dto.SupplierRequest;
import com.inventori.fnb.dto.SupplierItemPriceRequest;
import com.inventori.fnb.entity.Supplier;
import com.inventori.fnb.service.MasterDataService;
import com.inventori.fnb.service.SupplierItemPriceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
@RestController
@RequestMapping("/api/suppliers")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE','PURCHASING')")
@Tag(name = "Supplier", description = "Master data supplier")
public class SupplierController {
    private final MasterDataService service;
    private final SupplierItemPriceService supplierPrices;
    public SupplierController(MasterDataService service, SupplierItemPriceService supplierPrices) {
        this.service = service;
        this.supplierPrices = supplierPrices;
    }
    @GetMapping @Operation(summary = "Daftar supplier aktif")
    public List<SupplierView> list() { return service.activeSuppliers().stream().map(SupplierView::from).toList(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Tambah supplier")
    public SupplierView create(@Valid @RequestBody SupplierRequest r) { return SupplierView.from(service.createSupplier(r.name(), r.contactName(), r.phone(), r.email(), r.leadTimeDays())); }
    @PutMapping("/{id}") @Operation(summary = "Perbarui supplier")
    public SupplierView update(@PathVariable Long id, @Valid @RequestBody SupplierRequest r) { return SupplierView.from(service.updateSupplier(id, r.name(), r.contactName(), r.phone(), r.email(), r.leadTimeDays())); }
    @PatchMapping("/{id}/deactivate") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Nonaktifkan supplier")
    public void deactivate(@PathVariable Long id) { service.deactivateSupplier(id); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('SUPER_ADMIN')") @Operation(summary = "Hapus supplier tanpa riwayat penerimaan")
    public void delete(@PathVariable Long id) { service.deleteSupplier(id); }
    @GetMapping("/{id}/items") @Operation(summary = "Daftar SKU dan harga supplier")
    public List<SupplierItemPriceView> items(@PathVariable Long id) {
        return supplierPrices.findForSupplier(id).stream().map(SupplierItemPriceView::from).toList();
    }
    @PutMapping("/{id}/items/{sku}") @Operation(summary = "Simpan harga supplier untuk SKU")
    public SupplierItemPriceView setItemPrice(@PathVariable Long id, @PathVariable String sku,
                                               @Valid @RequestBody SupplierItemPriceRequest request) {
        return SupplierItemPriceView.from(supplierPrices.setPrice(id, sku, request.unitPrice()));
    }
    public record SupplierItemPriceView(String sku, String itemName, String unit, java.math.BigDecimal unitPrice) {
        static SupplierItemPriceView from(com.inventori.fnb.entity.SupplierItemPrice price) {
            return new SupplierItemPriceView(price.getItem().getSku(), price.getItem().getName(),
                    price.getItem().getBaseUnit(), price.getUnitPrice());
        }
    }
    public record SupplierView(Long id, String name, String contactName, String phone, String email, int leadTimeDays, boolean active) {
        static SupplierView from(Supplier s) { return new SupplierView(s.getId(), s.getName(), s.getContactName(), s.getPhone(), s.getEmail(), s.getLeadTimeDays(), s.isActive()); }
    }
}
