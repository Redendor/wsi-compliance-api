package com.nicolasribas.wsi.organization;

import com.nicolasribas.wsi.organization.TechnicianDtos.TechnicianComplianceSummary;
import com.nicolasribas.wsi.organization.TechnicianDtos.TechnicianRequest;
import com.nicolasribas.wsi.organization.TechnicianDtos.TechnicianResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/technicians")
@Tag(name = "Technicians", description = "Field technicians (internal and third-party) and compliance eligibility")
public class TechnicianController {

    private final TechnicianService service;

    public TechnicianController(TechnicianService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List all registered technicians")
    public List<TechnicianResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}/compliance-summary")
    @Operation(summary = "Compute technician document compliance summary and visit eligibility")
    public TechnicianComplianceSummary complianceSummary(@PathVariable Long id) {
        return service.getComplianceSummary(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST', 'COORDINATOR')")
    @Operation(summary = "Register a new technician")
    public TechnicianResponse create(@Valid @RequestBody TechnicianRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST', 'COORDINATOR')")
    @Operation(summary = "Update technician information")
    public TechnicianResponse update(@PathVariable Long id, @Valid @RequestBody TechnicianRequest request) {
        return service.update(id, request);
    }
}
