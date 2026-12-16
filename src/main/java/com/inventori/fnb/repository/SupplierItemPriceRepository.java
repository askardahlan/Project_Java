package com.inventori.fnb.repository;

import com.inventori.fnb.entity.SupplierItemPrice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SupplierItemPriceRepository extends JpaRepository<SupplierItemPrice, Long> {
    @EntityGraph(attributePaths = "item")
    List<SupplierItemPrice> findAllBySupplier_IdOrderByItem_NameAsc(Long supplierId);
    Optional<SupplierItemPrice> findBySupplier_IdAndItem_Sku(Long supplierId, String sku);
}
