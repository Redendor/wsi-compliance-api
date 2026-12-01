package com.nicolasribas.wsi.job;

import com.nicolasribas.wsi.job.JobDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Service Orders & Scheduling", description = "Field service orders, technician allocation timeline and compliance verification")
public class JobController {

    private final JobService service;

    public JobController(JobService service) {
        this.service = service;
    }

    @GetMapping("/service-orders")
    @Operation(summary = "List service orders")
    public List<ServiceOrderResponse> findAllOrders() {
        return service.findAllOrders();
    }

    @PostMapping("/service-orders")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    @Operation(summary = "Create a field service order")
    public ServiceOrderResponse createOrder(@Valid @RequestBody ServiceOrderCreateRequest request) {
        return service.createOrder(request);
    }

    @PatchMapping("/service-orders/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    @Operation(summary = "Update service order execution status")
    public ServiceOrderResponse updateOrderStatus(@PathVariable Long id,
                                                  @Valid @RequestBody ServiceOrderStatusRequest request) {
        return service.updateOrderStatus(id, request);
    }

    @PostMapping("/service-orders/{id}/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
    @Operation(summary = "Schedule a technician onto a service order and verify document compliance")
    public ScheduleResponse assignTechnician(@PathVariable Long id,
                                             @Valid @RequestBody ScheduleAssignRequest request) {
        return service.assignTechnician(id, request);
    }

    @GetMapping("/schedules/timeline")
    @Operation(summary = "List technician field allocation timeline")
    public List<ScheduleResponse> timeline() {
        return service.getTimeline();
    }
}
