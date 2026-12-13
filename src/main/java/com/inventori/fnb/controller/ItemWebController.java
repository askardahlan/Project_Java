package com.inventori.fnb.controller;

import com.inventori.fnb.exception.SafeErrorMessage;

import com.inventori.fnb.dto.ItemBatchView;
import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.QuantityUnit;
import com.inventori.fnb.repository.ItemBatchRepository;
import com.inventori.fnb.service.MasterDataService;
import com.inventori.fnb.service.ItemImageStorageService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
@RequestMapping("/items")
public class ItemWebController {
    private final MasterDataService masterData;
    private final ItemBatchRepository batches;
    private final ItemImageStorageService itemImages;
    public ItemWebController(MasterDataService masterData, ItemBatchRepository batches, ItemImageStorageService itemImages) {
        this.masterData = masterData; this.batches = batches; this.itemImages = itemImages;
    }

    @GetMapping
    public String list(Model model) { model.addAttribute("items", masterData.activeItems()); return "items/list"; }

    @GetMapping("/new")
    public String createForm(Model model) { model.addAttribute("categories", Item.Category.values()); return "items/form"; }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable String id, Model model) {
        model.addAttribute("item", masterData.activeItem(id));
        model.addAttribute("categories", Item.Category.values());
        return "items/form";
    }

    @PostMapping
    public String create(@RequestParam String sku, @RequestParam String name,
                         @RequestParam Item.Category category, @RequestParam String baseUnit,
                         @RequestParam String minStock, @RequestParam boolean perishable,
                         @RequestParam(required = false) org.springframework.web.multipart.MultipartFile imageFile,
                         RedirectAttributes flash) {
        String imagePath = null;
        try {
            BigDecimal enteredMinimum = parseMinimumStock(minStock);
            BigDecimal minimumInBaseUnit = QuantityUnit.toBaseQuantityAllowZero(enteredMinimum, baseUnit, baseUnit);
            imagePath = itemImages.store(imageFile);
            masterData.createItem(sku, name, category, baseUnit, minimumInBaseUnit, perishable, imagePath);
            flash.addFlashAttribute("success", "Barang berhasil ditambahkan.");
            return "redirect:/items";
        } catch (RuntimeException exception) {
            itemImages.delete(imagePath);
            flash.addFlashAttribute("error", SafeErrorMessage.from(exception));
            return "redirect:/items/new";
        }
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable String id, @RequestParam String name,
                         @RequestParam Item.Category category, @RequestParam String baseUnit,
                         @RequestParam String minStock, @RequestParam boolean perishable,
                         RedirectAttributes flash) {
        try {
            BigDecimal enteredMinimum = parseMinimumStock(minStock);
            BigDecimal minimumInBaseUnit = QuantityUnit.toBaseQuantityAllowZero(enteredMinimum, baseUnit, baseUnit);
            masterData.updateItem(id, name, category, baseUnit, minimumInBaseUnit, perishable);
            flash.addFlashAttribute("success", "Barang berhasil diperbarui.");
            return "redirect:/items";
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error", SafeErrorMessage.from(exception));
            return "redirect:/items/" + id + "/edit";
        }
    }

    private BigDecimal parseMinimumStock(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Stok minimum wajib diisi.");
        String normalized = value.trim().replace(',', '.');
        if (!normalized.matches("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")) {
            throw new IllegalArgumentException("Stok minimum harus berupa angka desimal yang valid.");
        }
        BigDecimal minimum = new BigDecimal(normalized);
        if (minimum.signum() < 0) throw new IllegalArgumentException("Stok minimum tidak boleh negatif.");
        return minimum;
    }

    @GetMapping({"/{id}", "/{id}/batches"})
    @Transactional(readOnly = true)
    public String detail(@PathVariable String id, Model model) {
        Item item = masterData.activeItems().stream().filter(row -> row.getSku().equals(id)).findFirst()
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("item", item);
        model.addAttribute("batches", batches.findAllByItemSku(id).stream().map(ItemBatchView::from).toList());
        return "items/detail";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable String id, RedirectAttributes flash) {
        masterData.deactivateItem(id); flash.addFlashAttribute("success", "Barang dinonaktifkan."); return "redirect:/items";
    }
}
