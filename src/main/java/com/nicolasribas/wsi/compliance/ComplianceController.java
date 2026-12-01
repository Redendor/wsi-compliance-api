package com.nicolasribas.wsi.compliance;

import com.nicolasribas.wsi.compliance.ComplianceDtos.AlertCheckRunResponse;
import com.nicolasribas.wsi.compliance.ComplianceDtos.AlertLogResponse;
import com.nicolasribas.wsi.compliance.ComplianceDtos.ComplianceDashboardResponse;
import com.nicolasribas.wsi.compliance.ComplianceDtos.ExpiringDocumentItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/compliance")
@Tag(name = "Compliance & Alert Routing", description = "Automated expiration scanning, sector routing, audit logs and compliance KPIs")
public class ComplianceController {

    private final ComplianceAlertService service;

    public ComplianceController(ComplianceAlertService service) {
        this.service = service;
    }

    @GetMapping("/expiring")
    @Operation(summary = "List approved documents expiring within N days (or already expired)")
    public List<ExpiringDocumentItem> getExpiring(@RequestParam(defaultValue = "30") int days) {
        return service.findExpiringDocuments(days);
    }

    @PostMapping("/run-check")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST', 'SAFETY_ANALYST')")
    @Operation(summary = "Run compliance expiration scan and route alerts to responsible sectors")
    public AlertCheckRunResponse runCheck() {
        return service.runExpirationCheckAndRoute();
    }

    @GetMapping("/alerts")
    @Operation(summary = "Retrieve dispatched compliance alert logs")
    public List<AlertLogResponse> getAlerts() {
        return service.findAllAlerts();
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Retrieve workforce compliance KPIs for operational dashboards")
    public ComplianceDashboardResponse getDashboard() {
        return service.getDashboard();
    }
}
