package com.inventori.fnb.scheduler;

import com.inventori.fnb.service.AlertService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InventoryAlertScheduler {
    private final AlertService alertService;
    public InventoryAlertScheduler(AlertService alertService) { this.alertService = alertService; }

    @Scheduled(fixedDelayString = "${inventory.alert.refresh-ms:30000}", initialDelayString = "${inventory.alert.initial-delay-ms:15000}")
    public void refreshInventoryAlerts() { alertService.refreshAlerts(); }
}
