package com.inventori.fnb.service;

import com.inventori.fnb.entity.SupplierItemPrice;
import com.inventori.fnb.exception.ResourceNotFoundException;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.SupplierItemPriceRepository;
import com.inventori.fnb.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class SupplierItemPriceService {
    private final SupplierItemPriceRepository prices;
    private final SupplierRepository suppliers;
    private final ItemRepository items;

    public SupplierItemPriceService(SupplierItemPriceRepository prices, SupplierRepository suppliers, ItemRepository items) {
        this.prices = prices;
        this.suppliers = suppliers;
        this.items = items;
    }

    @Transactional(readOnly = true)
    public List<SupplierItemPrice> findForSupplier(Long supplierId) {
        requireActiveSupplier(supplierId);
        return prices.findAllBySupplier_IdOrderByItem_NameAsc(supplierId);
    }

    @Transactional
    public SupplierItemPrice setPrice(Long supplierId, String sku, BigDecimal unitPrice) {
        var supplier = requireActiveSupplier(supplierId);
        var item = items.findById(sku).filter(i -> i.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Barang aktif dengan SKU tersebut tidak ditemukan."));
        if (unitPrice == null || unitPrice.signum() < 0) throw new IllegalArgumentException("Harga supplier tidak boleh negatif.");
        final BigDecimal normalized;
        try {
            normalized = unitPrice.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Harga supplier maksimal memiliki 2 angka desimal.");
        }
        if (normalized.precision() - normalized.scale() > 12) throw new IllegalArgumentException("Harga supplier melebihi batas database.");
        SupplierItemPrice price = prices.findBySupplier_IdAndItem_Sku(supplierId, sku)
                .orElseGet(() -> new SupplierItemPrice(supplier, item, normalized));
        price.setUnitPrice(normalized);
        return prices.saveAndFlush(price);
    }

    @Transactional(readOnly = true)
    public BigDecimal priceFor(Long supplierId, String sku) {
        if (supplierId == null) return null;
        return prices.findBySupplier_IdAndItem_Sku(supplierId, sku).map(SupplierItemPrice::getUnitPrice).orElse(null);
    }

    private com.inventori.fnb.entity.Supplier requireActiveSupplier(Long id) {
        return suppliers.findById(id).filter(s -> s.isActive())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier aktif tidak ditemukan."));
    }
}
