package com.inventori.fnb.controller;
import com.inventori.fnb.dto.MenuPackageRequest;
import com.inventori.fnb.dto.PackageResponse;
import com.inventori.fnb.service.MenuPackageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequestMapping("/api/menu-packages")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','OPERATIONAL_MANAGER','HEAD_WAREHOUSE')")
@Tag(name = "Menu Resep", description = "Konfigurasi komposisi resep menu")
public class MenuPackageController {
    private final MenuPackageService service;
    public MenuPackageController(MenuPackageService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Buat menu resep")
    public PackageResponse create(@Valid @RequestBody MenuPackageRequest r) { return save(null, r); }
    @PutMapping("/{id}") @Operation(summary = "Perbarui menu resep")
    public PackageResponse update(@PathVariable Long id, @Valid @RequestBody MenuPackageRequest r) { return save(id, r); }
    private PackageResponse save(Long id, MenuPackageRequest r) { return PackageResponse.from(service.saveRecipe(id, r.name(), r.items().stream().map(i -> i.itemId()).toList(), r.items().stream().map(i -> i.quantity()).toList())); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Hapus menu resep")
    public void delete(@PathVariable Long id) { service.deleteRecipe(id); }
}
