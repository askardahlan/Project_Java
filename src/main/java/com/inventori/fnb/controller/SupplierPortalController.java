package com.inventori.fnb.controller;

import com.inventori.fnb.service.SupplierPortalService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/supplier-portal")
@PreAuthorize("hasRole('SUPPLIER')")
public class SupplierPortalController {
    private final SupplierPortalService portal;

    public SupplierPortalController(SupplierPortalService portal) { this.portal = portal; }

    @GetMapping("/profile")
    public SupplierPortalService.SupplierProfile profile(Principal principal) {
        return portal.profile(principal.getName());
    }

    @GetMapping("/deliveries")
    public List<SupplierPortalService.DeliveryView> deliveries(Principal principal) {
        return portal.deliveries(principal.getName());
    }
}
