package com.inventori.fnb.controller;

import com.inventori.fnb.exception.SafeErrorMessage;

import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.MenuPackageRepository;
import com.inventori.fnb.service.MenuPackageService;
import com.inventori.fnb.service.PackageOrderService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class PackageWebController {
    private final MenuPackageRepository packages;
    private final ItemRepository items;
    private final MenuPackageService menuPackages;
    private final PackageOrderService orders;

    public PackageWebController(MenuPackageRepository packages, ItemRepository items,
                                MenuPackageService menuPackages, PackageOrderService orders) {
        this.packages = packages;
        this.items = items;
        this.menuPackages = menuPackages;
        this.orders = orders;
    }

    @GetMapping("/packages")
    @Transactional(readOnly = true)
    public String list(Model model) {
        model.addAttribute("packages", packages.findAllByActiveTrueOrderByNameAsc());
        model.addAttribute("items", items.findAllByActiveTrueOrderByNameAsc());
        return "packages/list";
    }

    @GetMapping("/packages/{id}/edit")
    @Transactional(readOnly = true)
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("packages", packages.findAllByActiveTrueOrderByNameAsc());
        model.addAttribute("items", items.findAllByActiveTrueOrderByNameAsc());
        model.addAttribute("selectedRecipe", packages.findByIdWithComponents(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu paket tidak ditemukan.")));
        return "packages/list";
    }

    @PostMapping("/packages")
    public String save(@RequestParam(required = false) Long id, @RequestParam String name,
                       @RequestParam("itemId") List<String> itemIds,
                       @RequestParam("quantity") List<BigDecimal> quantities, RedirectAttributes flash) {
        try {
            menuPackages.saveRecipe(id, name, itemIds, quantities);
            flash.addFlashAttribute("success", "Resep menu paket berhasil disimpan.");
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error", SafeErrorMessage.from(exception));
        }
        return "redirect:/packages";
    }

    @PostMapping({"/packages/{id}/delete", "/packages/{id}/deactivate"})
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        try {
            menuPackages.deleteRecipe(id);
            flash.addFlashAttribute("success", "Menu paket dan komposisi BOM berhasil dihapus.");
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error", SafeErrorMessage.from(exception));
        }
        return "redirect:/packages";
    }

    @GetMapping("/cashier")
    @Transactional(readOnly = true)
    public String cashier(Model model) {
        model.addAttribute("packages", packages.findAllByActiveTrueOrderByNameAsc());
        return "packages/cashier";
    }

    @PostMapping("/cashier/orders")
    public String order(@RequestParam Long packageId, @RequestParam BigDecimal portions,
                        @RequestParam(required = false) String reference, RedirectAttributes flash) {
        try {
            orders.processOrder(packageId, portions,
                    reference == null || reference.isBlank() ? "WEB-POS" : reference.trim());
            flash.addFlashAttribute("success", "Pesanan berhasil diproses dan stok bahan dipotong dengan FEFO.");
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error", SafeErrorMessage.from(exception));
        }
        return "redirect:/cashier";
    }
}
