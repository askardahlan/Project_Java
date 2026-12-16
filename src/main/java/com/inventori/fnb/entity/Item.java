package com.inventori.fnb.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "items")
public class Item {
    public enum Category { RAW_MATERIAL, PACKAGING, FINISHED_GOOD }
    @Id
    @Column(name = "sku", nullable = false, length = 40)
    private String sku;
    @Column(nullable = false, unique = true, length = 80)
    private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private Category category = Category.RAW_MATERIAL;
    @Column(name = "base_unit", nullable = false, length = 20)
    private String baseUnit;
    @Column(name = "conversion_unit", nullable = false, length = 20)
    private String conversionUnit;
    @Column(name = "conversion_factor", nullable = false, precision = 14, scale = 3)
    private BigDecimal conversionFactor = BigDecimal.ONE;
    @Column(name = "unit_price", nullable = false, precision = 14, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;
    @Column(name = "current_stock", nullable = false, precision = 14, scale = 3)
    private BigDecimal currentStock = BigDecimal.ZERO;
    @Column(name = "min_stock", nullable = false, precision = 14, scale = 3)
    private BigDecimal minStock = BigDecimal.ZERO;
    @Column(name = "is_perishable", nullable = false)
    private boolean perishable;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "image_path", length = 255)
    private String imagePath;
    @Column(name = "default_expired_date")
    private LocalDate defaultExpiryDate;

    protected Item() {}
    public Item(String sku, String name, Category category, String baseUnit, String conversionUnit,
                BigDecimal conversionFactor, BigDecimal minStock, boolean perishable) {
        this.sku = sku; this.name = name; this.category = category; this.baseUnit = baseUnit;
        this.conversionUnit = conversionUnit; this.conversionFactor = conversionFactor;
        this.minStock = minStock; this.perishable = perishable;
    }
    public String getId() { return sku; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public String getBaseUnit() { return QuantityUnit.canonicalBaseUnit(baseUnit); }
    public String getConversionUnit() { return conversionUnit; }
    public BigDecimal getConversionFactor() { return conversionFactor; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getCurrentStock() { return currentStock; }
    public BigDecimal getMinStock() { return minStock; }
    public BigDecimal getMinimumStock() { return minStock; }
    public boolean isPerishable() { return perishable; }
    public boolean isActive() { return active; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public LocalDate getDefaultExpiryDate() { return defaultExpiryDate; }
    public void setDefaultExpiryDate(LocalDate defaultExpiryDate) { this.defaultExpiryDate = defaultExpiryDate; }
    public void update(String sku, String name, Category category, String baseUnit, String conversionUnit,
                       BigDecimal conversionFactor, BigDecimal minStock, boolean perishable) {
        if (!this.sku.equals(sku)) throw new IllegalArgumentException("SKU tidak dapat diubah karena menjadi kunci barang.");
        this.name = name; this.category = category; this.baseUnit = QuantityUnit.canonicalBaseUnit(baseUnit);
        this.conversionUnit = conversionUnit; this.conversionFactor = conversionFactor;
        this.minStock = minStock; this.perishable = perishable;
    }
    public void deactivate() { this.active = false; }
    public void adjustStock(BigDecimal delta) { this.currentStock = this.currentStock.add(delta); }
}
