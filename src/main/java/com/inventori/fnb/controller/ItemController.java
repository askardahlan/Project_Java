package com.inventori.fnb.controller;
import com.inventori.fnb.dto.ItemCreateRequest;
import com.inventori.fnb.dto.ItemResponse;
import com.inventori.fnb.service.MasterDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/items")
@Tag(name = "Barang", description = "Master data barang")
public class ItemController {
    private final MasterDataService service;
    public ItemController(MasterDataService service) { this.service = service; }
    @GetMapping @Operation(summary = "Daftar barang aktif")
    public List<ItemResponse> list() { return service.activeItems().stream().map(ItemResponse::from).toList(); }
    @GetMapping("/{sku}") @Operation(summary = "Detail barang")
    public ItemResponse get(@PathVariable String sku) { return ItemResponse.from(service.activeItem(sku)); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Tambah barang")
    public ItemResponse create(@Valid @RequestBody ItemCreateRequest r) { return ItemResponse.from(service.createItem(r.sku(), r.name(), r.category(), r.baseUnit(), r.conversionUnit(), r.conversionFactor(), r.minimumStock(), r.perishable())); }
    @PutMapping("/{sku}") @Operation(summary = "Perbarui barang")
    public ItemResponse update(@PathVariable String sku, @Valid @RequestBody ItemCreateRequest r) { return ItemResponse.from(service.updateItem(sku, r.sku(), r.name(), r.category(), r.baseUnit(), r.conversionUnit(), r.conversionFactor(), r.minimumStock(), r.perishable())); }
    @DeleteMapping("/{sku}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Nonaktifkan barang")
    public void deactivate(@PathVariable String sku) { service.deactivateItem(sku); }
}
