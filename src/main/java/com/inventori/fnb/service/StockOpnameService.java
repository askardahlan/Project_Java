package com.inventori.fnb.service;

import com.inventori.fnb.entity.StockOpname;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.StockOpnameRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

@Service
public class StockOpnameService {
    private static final Set<String> REASONS = Set.of("DAMAGED", "EXPIRED", "LOST", "INPUT_ERROR");

    private final ItemRepository items;
    private final StockOpnameRepository opnames;
    private final InventoryService inventory;

    public StockOpnameService(ItemRepository items, StockOpnameRepository opnames, InventoryService inventory) {
        this.items = items;
        this.opnames = opnames;
        this.inventory = inventory;
    }

    @Transactional
    public StockOpname submit(String itemId, BigDecimal physicalQty, String reason, String reference, String submittedBy) {
        BigDecimal counted = quantity3(physicalQty);
        if (counted.signum() < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stok fisik tidak boleh negatif.");
        requireLength(reference, 200, "Referensi stock opname");
        requireLength(submittedBy, 80, "Nama pengaju");
        validateReason(reason);
        var item = items.findLockedById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan."));
        return opnames.save(new StockOpname(item, item.getCurrentStock(), counted, reason, reference, submittedBy));
    }

    @Transactional
    public StockOpname submitDelta(String itemId, BigDecimal delta, String reason, String reference, String submittedBy) {
        BigDecimal adjustment = quantity3(delta);
        if (adjustment.signum() == 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selisih stok tidak boleh nol.");
        requireLength(reference, 200, "Referensi stock opname");
        requireLength(submittedBy, 80, "Nama pengaju");
        validateReason(reason);
        var item = items.findLockedById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan."));
        BigDecimal physicalQty = item.getCurrentStock().add(adjustment);
        if (physicalQty.signum() < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Penyesuaian tidak boleh membuat stok negatif.");
        return opnames.save(new StockOpname(item, item.getCurrentStock(), physicalQty, reason, reference, submittedBy));
    }

    @Transactional
    public void approve(Long id, String decidedBy) {
        StockOpname opname = findPending(id);
        inventory.adjustToPhysicalCount(opname.getItem().getId(), opname.getPhysicalQty(), opname.getReason(), opname.getReference());
        opname.approve(decidedBy);
    }

    @Transactional
    public void reject(Long id, String decidedBy) {
        findPending(id).reject(decidedBy);
    }

    private StockOpname findPending(Long id) {
        StockOpname opname = opnames.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pengajuan stock opname tidak ditemukan."));
        if (opname.getStatus() != StockOpname.Status.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pengajuan stock opname sudah diputuskan.");
        }
        return opname;
    }

    private BigDecimal quantity3(BigDecimal value) {
        if (value == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jumlah fisik wajib diisi.");
        try {
            value = value.setScale(3, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jumlah fisik maksimal memiliki 3 angka desimal.");
        }
        if (value.precision() - value.scale() > 11) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jumlah fisik melebihi batas kolom database.");
        return value;
    }

    private void requireLength(String value, int limit, String label) {
        if (value != null && value.length() > limit) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " maksimal " + limit + " karakter.");
    }

    private void validateReason(String reason) {
        if (!REASONS.contains(reason)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Alasan stock opname tidak valid.");
    }
}
