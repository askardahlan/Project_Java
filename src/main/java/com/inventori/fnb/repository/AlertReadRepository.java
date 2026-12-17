package com.inventori.fnb.repository;

import com.inventori.fnb.entity.AlertRead;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlertReadRepository extends JpaRepository<AlertRead, Long> {
    List<AlertRead> findAllByUser_Id(Long userId);
    boolean existsByAlert_IdAndUser_Id(Long alertId, Long userId);
}
