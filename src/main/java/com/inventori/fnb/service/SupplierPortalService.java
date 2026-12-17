package com.inventori.fnb.service;

import com.inventori.fnb.exception.ResourceNotFoundException;
import com.inventori.fnb.repository.ItemBatchRepository;
import com.inventori.fnb.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class SupplierPortalService {
    private final UserRepository users;
    private final ItemBatchRepository batches;

    public SupplierPortalService(UserRepository users, ItemBatchRepository batches) {
        this.users = users;
        this.batches = batches;
    }

    @Transactional(readOnly = true)
    public SupplierProfile profile(String username) {
        var supplier = supplierFor(username);
        return new SupplierProfile(supplier.getId(), supplier.getName(), supplier.getEmail(),
                supplier.getPhone(), supplier.getLeadTimeDays());
    }

    @Transactional(readOnly = true)
    public List<DeliveryView> deliveries(String username) {
        var supplier = supplierFor(username);
        return batches.findSupplierHistory(supplier.getId()).stream()
                .map(batch -> new DeliveryView(batch.getId(), batch.getItem().getSku(), batch.getItem().getName(),
                        batch.getInitialQty(), batch.getRemainingQty(), batch.getPurchasePrice(), batch.getExpiredDate()))
                .toList();
    }

    private com.inventori.fnb.entity.Supplier supplierFor(String username) {
        var user = users.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Akun supplier tidak ditemukan."));
        if (!user.getRoles().stream().anyMatch(role -> role.getName().equals("ROLE_SUPPLIER"))
                || user.getSupplier() == null || !user.getSupplier().isActive()) {
            throw new ResourceNotFoundException("Akun tidak terhubung ke supplier aktif.");
        }
        return user.getSupplier();
    }

    public record SupplierProfile(Long id, String name, String email, String phone, int leadTimeDays) {}
    public record DeliveryView(Long batchId, String sku, String itemName, BigDecimal receivedQty,
                               BigDecimal remainingQty, BigDecimal unitPrice, LocalDate expiryDate) {}
}
