package com.inventori.fnb.service;

import com.inventori.fnb.exception.ResourceNotFoundException;
import com.inventori.fnb.entity.Item;
import com.inventori.fnb.entity.ItemBatch;
import com.inventori.fnb.entity.MenuPackage;
import com.inventori.fnb.entity.PackageComponent;
import com.inventori.fnb.entity.StockMovement;
import com.inventori.fnb.entity.Supplier;
import com.inventori.fnb.entity.QuantityUnit;
import com.inventori.fnb.exception.InsufficientStockException;
import com.inventori.fnb.repository.ItemRepository;
import com.inventori.fnb.repository.ItemBatchRepository;
import com.inventori.fnb.repository.MenuPackageRepository;
import com.inventori.fnb.repository.StockMovementRepository;
import com.inventori.fnb.repository.SupplierRepository;
import com.inventori.fnb.repository.SupplierItemPriceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class InventoryService {
    private final ItemRepository items;
    private final StockMovementRepository movements;
    private final MenuPackageRepository recipes;
    private final ItemBatchRepository batches;
    private final SupplierRepository suppliers;
    private final SupplierItemPriceRepository supplierPrices;

    public InventoryService(ItemRepository items, StockMovementRepository movements,
                            MenuPackageRepository recipes, ItemBatchRepository batches, SupplierRepository suppliers,
                            SupplierItemPriceRepository supplierPrices) {
        this.items = items; this.movements = movements; this.recipes = recipes; this.batches = batches;
        this.suppliers = suppliers; this.supplierPrices = supplierPrices;
    }

    @Transactional
    public Item createItem(String name, String unit, BigDecimal minimum) {
        minimum = quantity3(minimum, "Stok minimum");
        if (minimum.signum() < 0) throw new IllegalArgumentException("Stok minimum tidak boleh negatif");
        String sku = "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String normalizedUnit = QuantityUnit.canonicalBaseUnit(unit);
        return items.save(new Item(sku, name, Item.Category.RAW_MATERIAL, normalizedUnit, normalizedUnit, BigDecimal.ONE, minimum, false));
    }

    @Transactional
    public Item createItem(String sku, String name, Item.Category category, String unit, String conversionUnit,
                           BigDecimal conversionFactor, BigDecimal minimum, boolean perishable) {
        if (sku == null || sku.isBlank() || sku.trim().length() > 40) throw new IllegalArgumentException("SKU wajib diisi dan maksimal 40 karakter.");
        if (name == null || name.isBlank() || name.trim().length() > 80) throw new IllegalArgumentException("Nama barang wajib diisi dan maksimal 80 karakter.");
        if (category == null) throw new IllegalArgumentException("Kategori barang wajib dipilih.");
        if (unit == null || unit.isBlank() || unit.trim().length() > 20) throw new IllegalArgumentException("Satuan dasar wajib dipilih.");
        if (conversionUnit == null || conversionUnit.isBlank() || conversionUnit.trim().length() > 20) {
            throw new IllegalArgumentException("Satuan konversi wajib diisi dan maksimal 20 karakter.");
        }
        minimum = quantity3(minimum, "Stok minimum");
        conversionFactor = quantity3(conversionFactor, "Faktor konversi");
        if (minimum.signum() < 0 || conversionFactor.signum() <= 0) throw new IllegalArgumentException("Stok minimum atau faktor konversi tidak valid");
        return items.save(new Item(sku.trim(), name.trim(), category, QuantityUnit.canonicalBaseUnit(unit), conversionUnit.trim(),
                conversionFactor, minimum, perishable));
    }

    @Transactional
    public Item createItem(String sku, String name, Item.Category category, String unit,
                           BigDecimal minimum, boolean perishable) {
        if (sku == null || sku.isBlank() || sku.trim().length() > 40) {
            throw new IllegalArgumentException("SKU wajib diisi dan maksimal 40 karakter.");
        }
        if (name == null || name.isBlank() || name.trim().length() > 80) {
            throw new IllegalArgumentException("Nama barang wajib diisi dan maksimal 80 karakter.");
        }
        String baseUnit = QuantityUnit.canonicalBaseUnit(unit);
        if (!Set.of("ML", "G", "Pcs").contains(baseUnit)) {
            throw new IllegalArgumentException("Satuan barang harus ml, g, atau pcs.");
        }
        if (items.findBySku(sku.trim()).isPresent()) {
            throw new org.springframework.dao.DuplicateKeyException("SKU sudah digunakan.");
        }
        return createItem(sku.trim(), name.trim(), category, baseUnit, baseUnit, BigDecimal.ONE, minimum, perishable);
    }

    @Transactional
    public StockMovement receive(String id, BigDecimal quantity, String reference) {
        String batchNumber = "B-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        return receive(id, batchNumber, quantity, BigDecimal.ZERO, null, reference);
    }

    @Transactional
    public StockMovement receive(String id, String batchNumber, BigDecimal quantity, BigDecimal purchasePrice,
                                 LocalDate expiredDate, String reference) {
        return receive(id, null, batchNumber, quantity, purchasePrice, expiredDate, reference);
    }

    @Transactional
    public StockMovement receive(String id, Long supplierId, String batchNumber, BigDecimal quantity, BigDecimal purchasePrice,
                                 LocalDate expiredDate, String reference) {
        return receive(id, supplierId, batchNumber, quantity, purchasePrice, expiredDate, reference, null);
    }

    @Transactional
    public StockMovement receive(String id, Long supplierId, BigDecimal quantity, BigDecimal purchasePrice,
                                 LocalDate expiredDate, String reference, String referenceDocumentPath) {
        String batchNumber = "B-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        return receive(id, supplierId, batchNumber, quantity, purchasePrice, expiredDate, reference, referenceDocumentPath);
    }

    @Transactional
    public StockMovement receive(String id, Long supplierId, String batchNumber, BigDecimal quantity, BigDecimal purchasePrice,
                                 LocalDate expiredDate, String reference, String referenceDocumentPath) {
        quantity = quantity3(quantity, "Jumlah penerimaan");
        if (quantity.signum() <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari nol");
        if (batchNumber == null || batchNumber.isBlank()) throw new IllegalArgumentException("Nomor batch wajib diisi");
        requireLength(batchNumber.trim(), 80, "Nomor batch");
        requireLength(reference, 200, "Referensi penerimaan");
        requireLength(referenceDocumentPath, 255, "Referensi dokumen");
        if (purchasePrice.precision() - purchasePrice.scale() > 12) throw new IllegalArgumentException("Harga beli melebihi batas kolom database.");
        Item ingredient = lockItem(id);
        Supplier supplier = supplierId == null ? null : suppliers.findById(supplierId).orElseThrow(() -> new ResourceNotFoundException("Supplier tidak ditemukan"));
        if (purchasePrice == null) {
            purchasePrice = supplierId == null ? ingredient.getUnitPrice()
                    : supplierPrices.findBySupplier_IdAndItem_Sku(supplierId, ingredient.getSku())
                    .map(com.inventori.fnb.entity.SupplierItemPrice::getUnitPrice).orElse(ingredient.getUnitPrice());
        }
        if (purchasePrice.signum() < 0) throw new IllegalArgumentException("Harga beli tidak valid");
        if (ingredient.isPerishable() && expiredDate == null) throw new IllegalArgumentException("Tanggal kadaluarsa wajib untuk barang perishable");
        ItemBatch batch = batches.save(new ItemBatch(ingredient, supplier, batchNumber.trim(), quantity,
                purchasePrice.setScale(2, RoundingMode.HALF_UP), expiredDate, referenceDocumentPath));
        ingredient.adjustStock(quantity);
        return movements.save(new StockMovement(ingredient, batch, StockMovement.Type.IN, quantity, reference, null));
    }

    @Transactional
    public List<StockMovement> consumeRecipe(Long recipeId, BigDecimal portions, String reference) {
        portions = quantity3(portions, "Jumlah porsi");
        if (portions.signum() <= 0) throw new IllegalArgumentException("Jumlah porsi harus lebih dari nol");
        requireLength(reference, 200, "Referensi order");
        MenuPackage recipe = recipes.findById(recipeId).orElseThrow(() -> new ResourceNotFoundException("Resep tidak ditemukan"));
        Map<String, BigDecimal> required = new TreeMap<>();
        for (PackageComponent line : recipe.getComponents()) {
            BigDecimal amount = quantity3(line.getQuantity().multiply(portions), "Kebutuhan resep");
            required.merge(line.getItem().getId(), amount, BigDecimal::add);
        }
        return consumeByFefo(required, StockMovement.Type.OUT_PACKAGE_ORDER, reference, null);
    }

    @Transactional
    public List<StockMovement> issueManual(String itemId, BigDecimal quantity, String reference) {
        return issueManual(itemId, quantity, "N/A", reference);
    }

    @Transactional
    public List<StockMovement> issueManual(String itemId, BigDecimal quantity, String nomorStruk, String noMeja) {
        BigDecimal amount = quantity3(quantity, "Jumlah barang keluar");
        if (amount.signum() <= 0) throw new IllegalArgumentException("Jumlah barang keluar harus lebih dari nol");
        if (nomorStruk == null || nomorStruk.isBlank()) throw new IllegalArgumentException("Nomor struk wajib diisi.");
        if (noMeja == null || noMeja.isBlank()) throw new IllegalArgumentException("No_meja wajib diisi.");
        requireLength(nomorStruk.trim(), 80, "Nomor struk");
        requireLength(noMeja.trim(), 40, "No_meja");
        return consumeByFefo(Map.of(itemId, amount),
                StockMovement.Type.OUT_MANUAL, noMeja.trim(), nomorStruk.trim());
    }

    @Transactional
    public List<StockMovement> adjustStock(String itemId, BigDecimal delta, String reason, String reference) {
        BigDecimal amount = quantity3(delta, "Selisih stok");
        if (amount.signum() == 0) throw new IllegalArgumentException("Selisih stok tidak boleh nol");
        requireLength(reference, 200, "Referensi adjustment");
        if (reason == null || !Set.of("DAMAGED", "EXPIRED", "LOST", "INPUT_ERROR").contains(reason)) {
            throw new IllegalArgumentException("Alasan adjustment harus DAMAGED, EXPIRED, LOST, atau INPUT_ERROR");
        }
        Item ingredient = lockItem(itemId);
        return postAdjustment(ingredient, amount, reason, reference);
    }

    @Transactional
    public List<StockMovement> adjustToPhysicalCount(String itemId, BigDecimal physicalQty, String reason, String reference) {
        physicalQty = quantity3(physicalQty, "Stok fisik");
        if (physicalQty.signum() < 0) throw new IllegalArgumentException("Stok fisik tidak boleh negatif");
        requireLength(reference, 200, "Referensi adjustment");
        if (reason == null || !Set.of("DAMAGED", "EXPIRED", "LOST", "INPUT_ERROR").contains(reason)) {
            throw new IllegalArgumentException("Alasan adjustment harus DAMAGED, EXPIRED, LOST, atau INPUT_ERROR");
        }
        Item item = lockItem(itemId);
        BigDecimal delta = physicalQty.subtract(item.getCurrentStock());
        if (delta.signum() == 0) return List.of();
        return postAdjustment(item, delta, reason, reference);
    }

    private List<StockMovement> postAdjustment(Item ingredient, BigDecimal amount, String reason, String reference) {
        if (amount.signum() > 0) {
            String batchNumber = "ADJ-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
            ItemBatch batch = batches.save(new ItemBatch(ingredient, null, batchNumber, amount, BigDecimal.ZERO, null));
            ingredient.adjustStock(amount);
            return List.of(movements.save(new StockMovement(ingredient, batch, StockMovement.Type.ADJUSTMENT, amount, reference, reason)));
        }
        return consumeLockedItem(ingredient, batches.findAvailableFefoLocked(ingredient.getId()), amount.negate(),
                StockMovement.Type.ADJUSTMENT, reference, reason);
    }

    private List<StockMovement> consumeByFefo(Map<String, BigDecimal> required, StockMovement.Type type,
                                                String reference, String reason) {
        Map<String, Item> lockedItems = new TreeMap<>();
        Map<String, List<ItemBatch>> lockedBatches = new TreeMap<>();
        for (String itemId : required.keySet()) {
            Item ingredient = lockItem(itemId);
            lockedItems.put(itemId, ingredient);
            lockedBatches.put(itemId, batches.findAvailableFefoLocked(itemId));
        }
        for (Map.Entry<String, BigDecimal> requirement : required.entrySet()) {
            BigDecimal available = lockedBatches.get(requirement.getKey()).stream()
                    .map(ItemBatch::getRemainingQty).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (available.compareTo(requirement.getValue()) < 0) {
                throw new InsufficientStockException("Stok " + lockedItems.get(requirement.getKey()).getName()
                        + " kurang " + requirement.getValue().toPlainString() + " " + lockedItems.get(requirement.getKey()).getBaseUnit()
                        + "; stok tersedia " + available.toPlainString() + " " + lockedItems.get(requirement.getKey()).getBaseUnit() + ".");
            }
        }
        List<StockMovement> result = new java.util.ArrayList<>();
        for (Map.Entry<String, BigDecimal> requirement : required.entrySet()) {
            result.addAll(consumeLockedItem(lockedItems.get(requirement.getKey()),
                    lockedBatches.get(requirement.getKey()), requirement.getValue(), type, reference, reason));
        }
        return result;
    }

    private List<StockMovement> consumeLockedItem(Item ingredient, List<ItemBatch> availableBatches,
                                                          BigDecimal quantity, StockMovement.Type type,
                                                          String reference, String reason) {
        BigDecimal remaining = quantity;
        List<StockMovement> result = new java.util.ArrayList<>();
        for (ItemBatch batch : availableBatches) {
            if (remaining.signum() == 0) break;
            BigDecimal allocated = remaining.min(batch.getRemainingQty());
            batch.deduct(allocated);
            BigDecimal signedQuantity = allocated.negate();
            StockMovement movement = type == StockMovement.Type.OUT_MANUAL
                    ? new StockMovement(ingredient, batch, type, signedQuantity, null, null, reason, reference)
                    : new StockMovement(ingredient, batch, type, signedQuantity, reference, reason);
            result.add(movements.save(movement));
            remaining = remaining.subtract(allocated);
        }
        if (remaining.signum() > 0) throw new InsufficientStockException("Stok batch tidak mencukupi.");
        ingredient.adjustStock(quantity.negate());
        return result;
    }

    private BigDecimal quantity3(BigDecimal value, String label) {
        if (value == null) throw new IllegalArgumentException(label + " wajib diisi");
        try { value = value.setScale(3, RoundingMode.UNNECESSARY); }
        catch (ArithmeticException exception) {
            throw new IllegalArgumentException(label + " maksimal memiliki 3 angka desimal");
        }
        if (value.precision() - value.scale() > 11) throw new IllegalArgumentException(label + " melebihi batas kolom database.");
        return value;
    }

    private void requireLength(String value, int limit, String label) {
        if (value != null && value.length() > limit) throw new IllegalArgumentException(label + " maksimal " + limit + " karakter.");
    }

    private Item lockItem(String id) {
        return items.findLockedById(id).orElseThrow(() -> new ResourceNotFoundException("Bahan tidak ditemukan"));
    }
}
