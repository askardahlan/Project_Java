package com.inventori.fnb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categories")
public class CategoryReference {
    @Id
    @Column(name = "code", nullable = false, length = 30)
    private String code;
    @Column(name = "name", nullable = false, unique = true, length = 80)
    private String name;

    protected CategoryReference() {}
}
