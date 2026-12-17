package com.inventori.fnb.repository;

import com.inventori.fnb.entity.ItemBatch;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ItemBatchRepository extends JpaRepository<ItemBatch, Long> {
    boolean existsBySupplier_Id(Long supplierId);

    @Query("select b from ItemBatch b join fetch b.item left join fetch b.supplier "
            + "where b.item.sku = :itemSku order by b.expiredDate asc, b.id asc")
    List<ItemBatch> findAllByItemSku(@Param("itemSku") String itemSku);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from ItemBatch b where b.item.sku = :itemSku and b.remainingQty > 0 order by b.expiredDate asc, b.id asc")
    List<ItemBatch> findAvailableFefoLocked(@Param("itemSku") String itemSku);

    @Query("select coalesce(sum(b.remainingQty), 0) from ItemBatch b where b.item.sku = :itemSku")
    BigDecimal sumRemainingByItemId(@Param("itemSku") String itemSku);

    @EntityGraph(attributePaths = "item")
    List<ItemBatch> findByRemainingQtyGreaterThanAndExpiredDateLessThanEqualOrderByExpiredDateAscIdAsc(
            BigDecimal minimumRemaining, LocalDate latestExpiry);

    @Query("select b from ItemBatch b where b.item.sku = :itemSku and b.remainingQty > 0 order by b.expiredDate asc, b.id asc")
    List<ItemBatch> findActiveBatchesByItemId(@Param("itemSku") String itemSku);

    @EntityGraph(attributePaths = "item")
    @Query("select b from ItemBatch b where b.supplier.id = :supplierId order by b.id desc")
    List<ItemBatch> findSupplierHistory(@Param("supplierId") Long supplierId);
}
