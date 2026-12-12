package com.inventori.fnb.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "stock_opnames", indexes = {
        @Index(name = "idx_stock_opnames_status_created", columnList = "status, created_at"),
        @Index(name = "idx_stock_opnames_item", columnList = "item_sku")
})
public class StockOpname {
    public enum Status { PENDING, APPROVED, REJECTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "item_sku", referencedColumnName = "sku", nullable = false)
    private Item item;

    @Column(name = "book_qty", nullable = false, precision = 14, scale = 3)
    private BigDecimal bookQty;

    @Column(name = "physical_qty", nullable = false, precision = 14, scale = 3)
    private BigDecimal physicalQty;

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal variance;

    @Column(nullable = false, length = 40)
    private String reason;

    @Column(name = "reference_note", length = 200)
    private String reference;

    @Convert(converter = StockOpnameStatusConverter.class)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @Column(name = "submitted_by", nullable = false, length = 80)
    private String submittedBy;

    @Column(name = "approved_by", length = 80)
    private String approvedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "approved_at")
    private Instant approvedAt;

    protected StockOpname() {}

    public StockOpname(Item item, BigDecimal bookQty, BigDecimal physicalQty, String reason,
                       String reference, String submittedBy) {
        this.item = item;
        this.bookQty = bookQty;
        this.physicalQty = physicalQty;
        this.variance = physicalQty.subtract(bookQty);
        this.reason = reason;
        this.reference = reference;
        this.submittedBy = submittedBy;
    }

    public Long getId() { return id; }
    public Item getItem() { return item; }
    public BigDecimal getBookQty() { return bookQty; }
    public BigDecimal getPhysicalQty() { return physicalQty; }
    public BigDecimal getVariance() { return variance; }
    public String getReason() { return reason; }
    public String getReference() { return reference; }
    public Status getStatus() { return status; }
    public String getSubmittedBy() { return submittedBy; }
    public String getApprovedBy() { return approvedBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getApprovedAt() { return approvedAt; }

    public void approve(String username) {
        decide(Status.APPROVED, username);
    }

    public void reject(String username) {
        decide(Status.REJECTED, username);
    }

    private void decide(Status decision, String username) {
        if (status != Status.PENDING) throw new IllegalStateException("Stock opname sudah diputuskan.");
        status = decision;
        approvedBy = username;
        approvedAt = Instant.now();
    }
}
