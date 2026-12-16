package com.inventori.fnb.service;

import com.inventori.fnb.exception.ResourceNotFoundException;
import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.QuantityUnit;
import com.inventori.fnb.entity.Supplier;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.ItemBatchRepository;
import com.inventori.fnb.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class MasterDataService {
    private final ItemRepository items;
    private final SupplierRepository suppliers;
    private final ItemBatchRepository batches;
    private final InventoryService inventoryService;

    public MasterDataService(ItemRepository items, SupplierRepository suppliers, ItemBatchRepository batches,
                             InventoryService inventoryService) {
        this.items = items; this.suppliers = suppliers; this.batches = batches; this.inventoryService = inventoryService;
    }

    @Transactional
    public Item createItem(String name, String baseUnit, BigDecimal minimumStock) {
        return inventoryService.createItem(name, baseUnit, minimumStock);
    }

    @Transactional
    public Item createItem(String sku, String name, Item.Category category, String baseUnit, String conversionUnit,
                           BigDecimal conversionFactor, BigDecimal minimumStock, boolean perishable) {
        return inventoryService.createItem(sku, name, category, baseUnit, conversionUnit,
                conversionFactor, minimumStock, perishable);
    }

    @Transactional
    public Item createItem(String sku, String name, Item.Category category, String baseUnit,
                           BigDecimal minimumStock, boolean perishable) {
        return inventoryService.createItem(sku, name, category, baseUnit, minimumStock, perishable);
    }

    @Transactional
    public Item createItem(String sku, String name, Item.Category category, String baseUnit,
                           BigDecimal minimumStock, boolean perishable, BigDecimal unitPrice) {
        Item item = inventoryService.createItem(sku, name, category, baseUnit, minimumStock, perishable);
        item.setUnitPrice(normalizePrice(unitPrice == null ? BigDecimal.ZERO : unitPrice));
        return item;
    }

    @Transactional
    public Item createItem(String sku, String name, Item.Category category, String baseUnit,
                           BigDecimal minimumStock, boolean perishable, String imagePath) {
        Item item = inventoryService.createItem(sku, name, category, baseUnit, minimumStock, perishable);
        item.setImagePath(imagePath);
        return item;
    }

    @Transactional
    public Item createItem(String sku, String name, Item.Category category, String baseUnit, String conversionUnit,
                           BigDecimal conversionFactor, BigDecimal minimumStock, boolean perishable, BigDecimal unitPrice) {
        Item item = createItem(sku, name, category, baseUnit, conversionUnit, conversionFactor, minimumStock, perishable);
        item.setUnitPrice(normalizePrice(unitPrice == null ? BigDecimal.ZERO : unitPrice));
        return item;
    }

    @Transactional(readOnly = true)
    public java.util.List<Item> activeItems() { return items.findAllByActiveTrueOrderByNameAsc(); }

    @Transactional(readOnly = true)
    public Item activeItem(String sku) {
        return items.findById(sku).filter(Item::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
    }

    @Transactional
    public Item updateItem(String sku, String name, Item.Category category, String baseUnit,
                           BigDecimal minimumStock, boolean perishable) {
        Item item = activeItem(sku);
        if (name == null || name.isBlank() || name.trim().length() > 80) {
            throw new IllegalArgumentException("Nama barang wajib diisi dan maksimal 80 karakter.");
        }
        if (items.existsByNameIgnoreCaseAndSkuNot(name.trim(), sku)) {
            throw new org.springframework.dao.DuplicateKeyException("Nama barang sudah digunakan.");
        }
        String normalizedUnit = QuantityUnit.canonicalBaseUnit(baseUnit);
        if (!Set.of("ML", "G", "Pcs").contains(normalizedUnit)) {
            throw new IllegalArgumentException("Satuan barang harus ml, g, atau pcs.");
        }
        if (minimumStock == null || minimumStock.signum() < 0) {
            throw new IllegalArgumentException("Stok minimum tidak boleh negatif.");
        }
        BigDecimal normalizedMinimum;
        try {
            normalizedMinimum = minimumStock.setScale(3, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Stok minimum maksimal 3 angka desimal.");
        }
        item.update(item.getSku(), name.trim(), category, normalizedUnit, item.getConversionUnit(),
                item.getConversionFactor(), normalizedMinimum, perishable);
        return item;
    }

    @Transactional
    public Item updateItem(String sku, String name, Item.Category category, String baseUnit,
                           BigDecimal minimumStock, boolean perishable, BigDecimal unitPrice) {
        Item item = updateItem(sku, name, category, baseUnit, minimumStock, perishable);
        if (unitPrice != null) item.setUnitPrice(normalizePrice(unitPrice));
        return item;
    }

    @Transactional
    public Item updateItem(String id, String sku, String name, Item.Category category, String baseUnit,
                           String conversionUnit, BigDecimal conversionFactor, BigDecimal minimumStock, boolean perishable) {
        Item item = items.findById(id).orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
        item.update(sku, name, category, baseUnit, conversionUnit, conversionFactor, minimumStock, perishable);
        return item;
    }

    @Transactional
    public Item updateItem(String id, String sku, String name, Item.Category category, String baseUnit,
                           String conversionUnit, BigDecimal conversionFactor, BigDecimal minimumStock,
                           boolean perishable, BigDecimal unitPrice) {
        Item item = updateItem(id, sku, name, category, baseUnit, conversionUnit, conversionFactor, minimumStock, perishable);
        if (unitPrice != null) item.setUnitPrice(normalizePrice(unitPrice));
        return item;
    }

    @Transactional
    public void deactivateItem(String id) {
        Item item = items.findById(id).orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
        item.deactivate();
    }

    @Transactional
    public Supplier createSupplier(String name, String contactName, String phone, String email, int leadTimeDays) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nama pemasok wajib diisi");
        requireLength(name.trim(), 80, "Nama supplier");
        requireLength(contactName, 100, "Nama kontak");
        validatePhone(phone);
        email = requireGmailEmail(email);
        requireLength(email, 160, "Email");
        if (leadTimeDays < 0) throw new IllegalArgumentException("Lead time tidak boleh negatif");
        return suppliers.save(new Supplier(name.trim(), contactName, phone, email, leadTimeDays));
    }

    @Transactional(readOnly = true)
    public java.util.List<Supplier> activeSuppliers() { return suppliers.findAllByActiveTrueOrderByNameAsc(); }

    @Transactional
    public Supplier updateSupplier(Long id, String name, String contact, String phone, String email, int leadTimeDays) {
        Supplier supplier = suppliers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Supplier tidak ditemukan"));
        if (name == null || name.isBlank() || leadTimeDays < 0) throw new IllegalArgumentException("Data supplier tidak valid");
        requireLength(name.trim(), 80, "Nama supplier");
        requireLength(contact, 100, "Nama kontak");
        validatePhone(phone);
        email = requireGmailEmail(email);
        requireLength(email, 160, "Email");
        supplier.update(name.trim(), contact, phone, email, leadTimeDays);
        return supplier;
    }

    @Transactional
    public void deactivateSupplier(Long id) {
        Supplier supplier = suppliers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Supplier tidak ditemukan"));
        supplier.deactivate();
    }

    @Transactional
    public void deleteSupplier(Long id) {
        Supplier supplier = suppliers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier tidak ditemukan"));
        if (batches.existsBySupplier_Id(id)) {
            throw new IllegalStateException("Supplier memiliki riwayat barang masuk dan tidak dapat dihapus.");
        }
        suppliers.delete(supplier);
    }

    private void requireLength(String value, int limit, String label) {
        if (value != null && value.length() > limit) throw new IllegalArgumentException(label + " maksimal " + limit + " karakter.");
    }

    private String requireGmailEmail(String email) {
        String value = email == null ? "" : email.trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Email supplier wajib diisi.");
        if (!Pattern.matches("(?i)^[A-Z0-9._%+-]+@gmail\\.com$", value)) {
            throw new IllegalArgumentException("Email harus berupa alamat Gmail yang valid dan berakhiran @gmail.com.");
        }
        return value;
    }

    private void validatePhone(String phone) {
        if (phone == null || phone.isBlank()) return;
        if (!Pattern.matches("^[0-9]{1,15}$", phone.trim())) {
            throw new IllegalArgumentException("Nomor telepon hanya boleh berisi angka dan maksimal 15 digit.");
        }
    }

    private BigDecimal normalizePrice(BigDecimal price) {
        if (price == null || price.signum() < 0) throw new IllegalArgumentException("Harga satuan tidak boleh negatif.");
        try {
            BigDecimal normalized = price.setScale(2, RoundingMode.UNNECESSARY);
            if (normalized.precision() - normalized.scale() > 12) throw new IllegalArgumentException("Harga satuan melebihi batas kolom database.");
            return normalized;
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Harga satuan maksimal memiliki 2 angka desimal.");
        }
    }
}
