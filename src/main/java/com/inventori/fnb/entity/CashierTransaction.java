package com.inventori.fnb.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cashier_transactions")
public class CashierTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_paket_id", nullable = false)
    private MenuPackage menuPackage;
    @Column(name = "menu_name", nullable = false, length = 100)
    private String menuName;
    @Column(name = "nomor_struk", nullable = false, length = 80)
    private String nomorStruk;
    @Column(name = "no_meja", nullable = false, length = 40)
    private String noMeja;
    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal portions;
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
    @OneToMany(mappedBy = "cashierTransaction")
    private List<StockMovement> movements = new ArrayList<>();

    protected CashierTransaction() {}
    public CashierTransaction(MenuPackage menuPackage, String nomorStruk, String noMeja, BigDecimal portions) {
        this.menuPackage = menuPackage;
        this.menuName = menuPackage.getName();
        this.nomorStruk = nomorStruk;
        this.noMeja = noMeja;
        this.portions = portions;
    }
    public Long getId() { return id; }
    public MenuPackage getMenuPackage() { return menuPackage; }
    public String getMenuName() { return menuName; }
    public String getNomorStruk() { return nomorStruk; }
    public void assignNomorStruk(String nomorStruk) { this.nomorStruk = nomorStruk; }
    public String getNoMeja() { return noMeja; }
    public BigDecimal getPortions() { return portions; }
    public Instant getCreatedAt() { return createdAt; }
    public List<StockMovement> getMovements() { return movements; }
    public void addMovement(StockMovement movement) {
        movements.add(movement);
        movement.setCashierTransaction(this);
        movement.setNomorStruk(nomorStruk);
        movement.setNoMeja(noMeja);
    }
}
