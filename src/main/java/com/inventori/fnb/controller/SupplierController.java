package com.inventori.fnb.controller;
import com.inventori.fnb.dto.SupplierRequest;
import com.inventori.fnb.entity.Supplier;
import com.inventori.fnb.service.MasterDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/suppliers")
@Tag(name = "Supplier", description = "Master data supplier")
public class SupplierController {
    private final MasterDataService service;
    public SupplierController(MasterDataService service) { this.service = service; }
    @GetMapping @Operation(summary = "Daftar supplier aktif")
    public List<SupplierView> list() { return service.activeSuppliers().stream().map(SupplierView::from).toList(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Tambah supplier")
    public SupplierView create(@Valid @RequestBody SupplierRequest r) { return SupplierView.from(service.createSupplier(r.name(), r.contactName(), r.phone(), r.email(), r.leadTimeDays())); }
    @PutMapping("/{id}") @Operation(summary = "Perbarui supplier")
    public SupplierView update(@PathVariable Long id, @Valid @RequestBody SupplierRequest r) { return SupplierView.from(service.updateSupplier(id, r.name(), r.contactName(), r.phone(), r.email(), r.leadTimeDays())); }
    @PatchMapping("/{id}/deactivate") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Nonaktifkan supplier")
    public void deactivate(@PathVariable Long id) { service.deactivateSupplier(id); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Hapus supplier tanpa riwayat penerimaan")
    public void delete(@PathVariable Long id) { service.deleteSupplier(id); }
    public record SupplierView(Long id, String name, String contactName, String phone, String email, int leadTimeDays, boolean active) {
        static SupplierView from(Supplier s) { return new SupplierView(s.getId(), s.getName(), s.getContactName(), s.getPhone(), s.getEmail(), s.getLeadTimeDays(), s.isActive()); }
    }
}
