package com.nicolasribas.wsi.job;

import com.nicolasribas.wsi.job.ServiceOrder.Priority;
import com.nicolasribas.wsi.job.ServiceOrder.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class JobDtos {

    public record ServiceOrderCreateRequest(
            @NotBlank @Size(max = 40) String orderCode,
            @NotNull Long clientCompanyId,
            @NotBlank @Size(max = 400) String description,
            @NotNull Priority priority,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate
    ) {}

    public record ServiceOrderStatusRequest(
            @NotNull Status status
    ) {}

    public record ServiceOrderResponse(
            Long id,
            String orderCode,
            Long clientCompanyId,
            String clientCompanyName,
            String description,
            Priority priority,
            Status status,
            LocalDate startDate,
            LocalDate endDate,
            Instant createdAt
    ) {
        public static ServiceOrderResponse from(ServiceOrder so) {
            return new ServiceOrderResponse(
                    so.getId(),
                    so.getOrderCode(),
                    so.getClientCompany().getId(),
                    so.getClientCompany().getName(),
                    so.getDescription(),
                    so.getPriority(),
                    so.getStatus(),
                    so.getStartDate(),
                    so.getEndDate(),
                    so.getCreatedAt()
            );
        }
    }

    public record ScheduleAssignRequest(
            @NotNull Long technicianId,
            @NotNull LocalDateTime scheduledStart,
            @NotNull LocalDateTime scheduledEnd,
            @Size(max = 400) String notes
    ) {}

    public record ScheduleResponse(
            Long id,
            Long serviceOrderId,
            String orderCode,
            String clientCompanyName,
            Long technicianId,
            String technicianName,
            LocalDateTime scheduledStart,
            LocalDateTime scheduledEnd,
            boolean complianceVerified,
            String complianceWarning,
            String notes,
            Instant createdAt
    ) {
        public static ScheduleResponse from(JobSchedule s, String warning) {
            return new ScheduleResponse(
                    s.getId(),
                    s.getServiceOrder().getId(),
                    s.getServiceOrder().getOrderCode(),
                    s.getServiceOrder().getClientCompany().getName(),
                    s.getTechnician().getId(),
                    s.getTechnician().getFullName(),
                    s.getScheduledStart(),
                    s.getScheduledEnd(),
                    s.isComplianceVerified(),
                    warning,
                    s.getNotes(),
                    s.getCreatedAt()
            );
        }
    }
}
