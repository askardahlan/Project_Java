package com.inventori.fnb.repository;

import com.inventori.fnb.entity.AlertNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;

public interface AlertNotificationRepository extends JpaRepository<AlertNotification, Long> {
    @EntityGraph(attributePaths = {"item", "batch", "batch.item"})
    List<AlertNotification> findByActiveTrue();
}
