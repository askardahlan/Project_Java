package com.inventori.fnb.repository;

import com.inventori.fnb.entity.CashierTransaction;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CashierTransactionRepository extends JpaRepository<CashierTransaction, Long> {
    @EntityGraph(attributePaths = {"menuPackage", "movements", "movements.item", "movements.batch"})
    List<CashierTransaction> findAllByOrderByCreatedAtDesc();
    Optional<CashierTransaction> findByNomorStruk(String nomorStruk);
}
