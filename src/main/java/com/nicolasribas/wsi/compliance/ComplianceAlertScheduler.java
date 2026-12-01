package com.nicolasribas.wsi.compliance;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class ComplianceAlertScheduler {

    private static final Logger log = LoggerFactory.getLogger(ComplianceAlertScheduler.class);

    private final ComplianceAlertService alertService;

    public ComplianceAlertScheduler(ComplianceAlertService alertService) {
        this.alertService = alertService;
    }

    @Scheduled(cron = "${app.compliance.alert-cron:0 0 8 * * *}")
    public void scheduledExpirationScan() {
        var result = alertService.runExpirationCheckAndRoute();
        log.info("Scheduled compliance check complete: scanned={} newAlerts={}",
                result.scannedDocuments(), result.newAlertsDispatched());
    }
}
