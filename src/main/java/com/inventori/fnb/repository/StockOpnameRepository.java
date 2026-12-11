package com.inventori.fnb.repository;

import com.inventori.fnb.entity.StockOpname;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockOpnameRepository extends JpaRepository<StockOpname, Long> {
    @EntityGraph(attributePaths = "item")
    List<StockOpname> findAllByOrderByCreatedAtDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select opname from StockOpname opname where opname.id = :id")
    Optional<StockOpname> findByIdForUpdate(@Param("id") Long id);
}
