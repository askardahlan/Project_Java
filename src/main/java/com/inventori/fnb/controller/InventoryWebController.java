package com.inventori.fnb.controller;

import com.inventori.fnb.exception.SafeErrorMessage;

import com.inventori.fnb.entity.Item;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.service.InventoryService;
import com.inventori.fnb.service.MasterDataService;
import com.inventori.fnb.service.StockOpnameService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Controller
public class InventoryWebController {
    private final InventoryService inventory;
    private final MasterDataService masterData;
    private final ItemRepository items;
    private final StockOpnameService stockOpnames;

    public InventoryWebController(InventoryService inventory, MasterDataService masterData, ItemRepository items,
                                  StockOpnameService stockOpnames) {
        this.inventory = inventory; this.masterData = masterData; this.items = items; this.stockOpnames = stockOpnames;
    }

    @GetMapping("/goods-in")
    public String goodsIn(Model model) { model.addAttribute("items", masterData.activeItems()); model.addAttribute("suppliers", masterData.activeSuppliers()); return "inventory/goods-in"; }

    @PostMapping("/goods-in")
    public String receive(@RequestParam Long itemId, @RequestParam Long supplierId, @RequestParam String batchNumber,
                          @RequestParam BigDecimal quantity, @RequestParam BigDecimal purchasePrice,
                          @RequestParam(required = false) java.time.LocalDate expiredDate,
                          @RequestParam(required = false) String reference, RedirectAttributes flash) {
        try {
            Item item = items.findById(itemId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan"));
            BigDecimal baseQuantity = quantity.multiply(item.getConversionFactor()).setScale(3, RoundingMode.UNNECESSARY);
            inventory.receive(itemId, supplierId, batchNumber, baseQuantity, purchasePrice, expiredDate, reference);
            flash.addFlashAttribute("success", "Penerimaan tersimpan sebagai batch " + batchNumber + ".");
            return "redirect:/goods-in";
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error", SafeErrorMessage.from(exception)); return "redirect:/goods-in";
        }
    }

    @GetMapping("/goods-out")
    public String goodsOut(Model model) { model.addAttribute("items", masterData.activeItems()); return "inventory/goods-out"; }

    @PostMapping("/goods-out")
    public String issue(@RequestParam Long itemId, @RequestParam BigDecimal quantity,
                        @RequestParam(required = false) String reference, RedirectAttributes flash) {
        try {
            inventory.issueManual(itemId, quantity, reference);
            flash.addFlashAttribute("success", "Barang keluar dicatat dengan alokasi FEFO.");
        } catch (RuntimeException exception) { flash.addFlashAttribute("error", SafeErrorMessage.from(exception)); }
        return "redirect:/goods-out";
    }

    @GetMapping("/adjustments")
    public String adjustmentForm(Model model) { model.addAttribute("items", masterData.activeItems()); model.addAttribute("reasons", new String[]{"DAMAGED", "EXPIRED", "LOST", "INPUT_ERROR"}); return "inventory/adjustment"; }

    @PostMapping("/adjustments")
    public String adjust(@RequestParam Long itemId, @RequestParam BigDecimal physicalQty, @RequestParam String reason,
                         @RequestParam(required = false) String reference, java.security.Principal principal,
                         RedirectAttributes flash) {
        try {
            var opname = stockOpnames.submit(itemId, physicalQty, reason, reference, principal.getName());
            flash.addFlashAttribute("success", "Hasil stock opname #" + opname.getId() + " dikirim dan menunggu persetujuan.");
        } catch (RuntimeException exception) { flash.addFlashAttribute("error", SafeErrorMessage.from(exception)); }
        return "redirect:/adjustments";
    }
}
