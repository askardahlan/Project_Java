package com.inventori.fnb.repository;

import com.inventori.fnb.entity.Item;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, String> {
    List<Item> findAllByActiveTrueOrderByNameAsc();
    Optional<Item> findBySku(String sku);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndSkuNot(String name, String sku); // untuk validasi saat Edit
    @Query("select i from Item i where i.active = true and i.currentStock <= i.minStock")
    List<Item> findAllWithLowStock();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Item i where i.sku = :sku")
    Optional<Item> findLockedById(@Param("sku") String sku);
}
