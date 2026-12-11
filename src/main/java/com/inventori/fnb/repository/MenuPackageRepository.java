package com.inventori.fnb.repository;

import com.inventori.fnb.entity.MenuPackage;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MenuPackageRepository extends JpaRepository<MenuPackage, Long> {
    @EntityGraph(attributePaths = {"components", "components.item"})
    List<MenuPackage> findAllByActiveTrueOrderByNameAsc();
    @EntityGraph(attributePaths = {"components", "components.item"})
    @Query("select p from MenuPackage p where p.id = :id")
    java.util.Optional<MenuPackage> findByIdWithComponents(@Param("id") Long id);
}
