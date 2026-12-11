package com.inventori.fnb.controller;

import com.inventori.fnb.exception.SafeErrorMessage;

import com.inventori.fnb.repository.StockOpnameRepository;
import com.inventori.fnb.service.StockOpnameService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class StockOpnameWebController {
    private final StockOpnameRepository opnames;
    private final StockOpnameService service;

    public StockOpnameWebController(StockOpnameRepository opnames, StockOpnameService service) {
        this.opnames = opnames;
        this.service = service;
    }

    @GetMapping("/adjustments/results")
    public String results(Model model) {
        model.addAttribute("opnames", opnames.findAllByOrderByCreatedAtDesc());
        return "inventory/opname-results";
    }

    @PostMapping("/adjustments/{id}/approve")
    public String approve(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        try {
            service.approve(id, principal.getName());
            flash.addFlashAttribute("success", "Stock opname disetujui dan stok diperbarui.");
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error", SafeErrorMessage.from(exception));
        }
        return "redirect:/adjustments/results";
    }

    @PostMapping("/adjustments/{id}/reject")
    public String reject(@PathVariable Long id, Principal principal, RedirectAttributes flash) {
        try {
            service.reject(id, principal.getName());
            flash.addFlashAttribute("success", "Pengajuan stock opname ditolak.");
        } catch (RuntimeException exception) {
            flash.addFlashAttribute("error", SafeErrorMessage.from(exception));
        }
        return "redirect:/adjustments/results";
    }
}
