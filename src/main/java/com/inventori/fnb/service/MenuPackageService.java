package com.inventori.fnb.service;

import com.inventori.fnb.exception.ResourceNotFoundException;
import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.MenuPackage;
import com.inventori.fnb.entity.PackageComponent;
import com.inventori.fnb.entity.QuantityUnit;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.MenuPackageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MenuPackageService {
    private final MenuPackageRepository packages;
    private final ItemRepository items;

    public MenuPackageService(MenuPackageRepository packages, ItemRepository items) {
        this.packages = packages;
        this.items = items;
    }

    @Transactional(readOnly = true)
    public List<MenuPackage> activePackages() { return packages.findAllByActiveTrueOrderByNameAsc(); }

    @Transactional
    public MenuPackage saveRecipe(Long id, String name, List<String> itemIds, List<BigDecimal> quantities) {
        if (name == null || name.isBlank() || name.trim().length() > 100) throw new IllegalArgumentException("Nama menu wajib diisi, maksimal 100 karakter.");
        if (itemIds == null || quantities == null || itemIds.isEmpty() || itemIds.size() != quantities.size()) {
            throw new IllegalArgumentException("Tambahkan setidaknya satu bahan dengan takaran yang valid.");
        }

        MenuPackage recipe = id == null ? new MenuPackage(name.trim()) : packages.findByIdWithComponents(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu Resep tidak ditemukan."));
        Map<String, PackageComponent> existing = new HashMap<>();
        recipe.getComponents().forEach(component -> existing.put(component.getItem().getId(), component));
        Set<String> submittedItems = new HashSet<>();
        List<PackageComponent> additions = new ArrayList<>();

        for (int index = 0; index < itemIds.size(); index++) {
            String itemId = itemIds.get(index);
            if (!submittedItems.add(itemId)) throw new IllegalArgumentException("Bahan yang sama tidak boleh ditambahkan dua kali.");
            Item item = items.findById(itemId).filter(Item::isActive)
                    .orElseThrow(() -> new IllegalArgumentException("Bahan tidak ditemukan atau sudah dinonaktifkan."));
            BigDecimal enteredQuantity = quantities.get(index);
            if (enteredQuantity == null || enteredQuantity.signum() <= 0) {
                throw new IllegalArgumentException("Takaran tiap bahan harus lebih dari nol.");
            }

            BigDecimal baseQuantity;
            try {
                baseQuantity = QuantityUnit.toBaseQuantity(enteredQuantity, item.getBaseUnit());
            } catch (ArithmeticException exception) {
                throw new IllegalArgumentException("Takaran " + QuantityUnit.recipeUnit(item.getBaseUnit())
                        + " tidak sesuai presisi stok. Masukkan bilangan bulat untuk G, ML, atau Pcs.");
            }

            PackageComponent component = existing.remove(itemId);
            if (component == null) additions.add(new PackageComponent(item, baseQuantity));
            else component.setQuantity(baseQuantity);
        }

        existing.values().forEach(recipe::removeComponent);
        additions.forEach(recipe::addComponent);
        recipe.setName(name.trim());
        return packages.saveAndFlush(recipe);
    }

    @Transactional
    public void deleteRecipe(Long id) {
        MenuPackage recipe = packages.findByIdWithComponents(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu Resep tidak ditemukan."));
        recipe.clearComponents();
        packages.delete(recipe);
        packages.flush();
    }
}
