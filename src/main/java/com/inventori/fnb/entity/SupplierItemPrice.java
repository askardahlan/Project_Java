package com.inventori.fnb.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "supplier_item_prices", uniqueConstraints =
        @UniqueConstraint(name = "uq_supplier_item_price", columnNames = {"supplier_id", "item_sku"}))
public class SupplierItemPrice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "item_sku", referencedColumnName = "sku", nullable = false)
    private Item item;
    @Column(name = "unit_price", nullable = false, precision = 14, scale = 2)
    private BigDecimal unitPrice;

    protected SupplierItemPrice() {}
    public SupplierItemPrice(Supplier supplier, Item item, BigDecimal unitPrice) {
        this.supplier = supplier;
        this.item = item;
        this.unitPrice = unitPrice;
    }
    public Long getId() { return id; }
    public Supplier getSupplier() { return supplier; }
    public Item getItem() { return item; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}
