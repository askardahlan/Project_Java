package com.inventori.fnb.controller;

import com.inventori.fnb.exception.SafeErrorMessage;

import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.QuantityUnit;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.service.InventoryService;
import com.inventori.fnb.service.BatchReferenceStorageService;
import com.inventori.fnb.service.MasterDataService;
import com.inventori.fnb.service.StockOpnameService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;

@Controller
public class InventoryWebController {
    private final InventoryService inventory;
    private final MasterDataService masterData;
    private final ItemRepository items;
    private final StockOpnameService stockOpnames;
    private final BatchReferenceStorageService batchReferenceStorage;

    public InventoryWebController(InventoryService inventory, MasterDataService masterData, ItemRepository items,
                                  StockOpnameService stockOpnames, BatchReferenceStorageService batchReferenceStorage) {
        this.inventory = inventory; this.masterData = masterData; this.items = items; this.stockOpnames = stockOpnames;
        this.batchReferenceStorage = batchReferenceStorage;
    }

    @GetMapping("/goods-in")
    public String goodsIn(@RequestParam(required = false) String itemId, Model model) {
        model.addAttribute("items", masterData.activeItems());
        model.addAttribute("suppliers", masterData.activeSuppliers());
        model.addAttribute("selectedItemSku", itemId);
        return "inventory/goods-in";
    }

    @PostMapping("/goods-in")
    public String receive(@RequestParam String itemId, @RequestParam Long supplierId, @RequestParam String batchNumber,
                          @RequestParam String quantity, @RequestParam String quantityUnit,
                          @RequestParam String purchasePrice,
                          @RequestParam(required = false) java.time.LocalDate expiredDate,
                          @RequestParam(required = false) MultipartFile referenceImage, RedirectAttributes flash) {
        String storedImagePath = null;
        try {
            Item item = items.findById(itemId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan"));
            BigDecimal enteredQuantity = parsePositiveQuantity(quantity);
            BigDecimal baseQuantity = QuantityUnit.toBaseQuantityAllowZero(enteredQuantity, quantityUnit, item.getBaseUnit());
            BigDecimal normalizedPurchasePrice = parseRupiahPrice(purchasePrice);
            storedImagePath = batchReferenceStorage.store(referenceImage);
            inventory.receive(itemId, supplierId, batchNumber, baseQuantity, normalizedPurchasePrice, expiredDate, null, storedImagePath);
            flash.addFlashAttribute("success", "Penerimaan tersimpan sebagai batch " + batchNumber + ".");
            return "redirect:/goods-in";
        } catch (RuntimeException exception) {
            batchReferenceStorage.delete(storedImagePath);
            flash.addFlashAttribute("error", SafeErrorMessage.from(exception)); return "redirect:/goods-in";
        }
    }

    @GetMapping("/goods-out")
    public String goodsOut(@RequestParam(required = false) String itemId, Model model) {
        model.addAttribute("items", masterData.activeItems());
        model.addAttribute("selectedItemSku", itemId);
        return "inventory/goods-out";
    }

    @PostMapping("/goods-out")
    public String issue(@RequestParam String itemId, @RequestParam String quantity, @RequestParam String quantityUnit,
                        @RequestParam(required = false) String reference, RedirectAttributes flash) {
        try {
            Item item = items.findById(itemId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan"));
            BigDecimal baseQuantity = QuantityUnit.toBaseQuantity(parsePositiveQuantity(quantity), quantityUnit, item.getBaseUnit());
            inventory.issueManual(itemId, baseQuantity, reference);
            flash.addFlashAttribute("success", "Barang keluar dicatat dengan alokasi FEFO.");
        } catch (RuntimeException exception) { flash.addFlashAttribute("error", SafeErrorMessage.from(exception)); }
        return "redirect:/goods-out";
    }

    private BigDecimal parsePositiveQuantity(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Jumlah wajib diisi.");
        String normalized = value.trim().replace(',', '.');
        if (!normalized.matches("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")) {
            throw new IllegalArgumentException("Jumlah harus berupa angka desimal yang valid.");
        }
        BigDecimal quantity = new BigDecimal(normalized);
        if (quantity.signum() <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari nol.");
        return quantity;
    }

    private BigDecimal parseRupiahPrice(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Harga beli wajib diisi.");
        String normalized = value.trim();
        if (!normalized.matches("(?:[0-9]+|[0-9]{1,3}(?:[.,][0-9]{3})+)")) {
            throw new IllegalArgumentException("Harga beli harus berupa angka Rupiah non-negatif.");
        }
        return new BigDecimal(normalized.replace(".", "").replace(",", "")).setScale(2);
    }

    @GetMapping("/adjustments")
    public String adjustmentForm(@RequestParam(required = false) String itemId, Model model) {
        model.addAttribute("items", masterData.activeItems());
        model.addAttribute("selectedItemSku", itemId);
        model.addAttribute("reasons", new String[]{"DAMAGED", "EXPIRED", "LOST", "INPUT_ERROR"});
        return "inventory/adjustment";
    }

    @PostMapping("/adjustments")
    public String adjust(@RequestParam String itemId, @RequestParam String physicalQty,
                         @RequestParam String quantityUnit, @RequestParam String reason,
                         java.security.Principal principal,
                         RedirectAttributes flash) {
        try {
            Item item = items.findById(itemId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan"));
            BigDecimal enteredQuantity = parseNonNegativeQuantity(physicalQty);
            BigDecimal baseQuantity = QuantityUnit.toBaseQuantity(enteredQuantity, quantityUnit, item.getBaseUnit());
            var opname = stockOpnames.submit(itemId, baseQuantity, reason, null, principal.getName());
            flash.addFlashAttribute("success", "Hasil stock opname #" + opname.getId() + " dikirim dan menunggu persetujuan.");
        } catch (RuntimeException exception) { flash.addFlashAttribute("error", SafeErrorMessage.from(exception)); }
        return "redirect:/adjustments";
    }

    private BigDecimal parseNonNegativeQuantity(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Jumlah fisik wajib diisi.");
        String normalized = value.trim().replace(',', '.');
        if (!normalized.matches("(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")) {
            throw new IllegalArgumentException("Jumlah fisik harus berupa angka desimal yang valid.");
        }
        BigDecimal quantity = new BigDecimal(normalized);
        if (quantity.signum() < 0) throw new IllegalArgumentException("Jumlah fisik tidak boleh negatif.");
        return quantity;
    }
}
