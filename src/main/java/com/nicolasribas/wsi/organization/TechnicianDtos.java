package com.nicolasribas.wsi.organization;

import com.nicolasribas.wsi.document.ComplianceDocument.ComplianceStatus;
import com.nicolasribas.wsi.organization.Technician.EmploymentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class TechnicianDtos {

    public record TechnicianRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Size(max = 40) String registrationCode,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(max = 100) String roleTitle,
            @NotNull EmploymentType employmentType,
            @NotNull Long companyId,
            Boolean active
    ) {}

    public record TechnicianResponse(
            Long id,
            String fullName,
            String registrationCode,
            String email,
            String roleTitle,
            EmploymentType employmentType,
            Long companyId,
            String companyName,
            boolean active,
            Instant createdAt
    ) {
        public static TechnicianResponse from(Technician t) {
            return new TechnicianResponse(
                    t.getId(),
                    t.getFullName(),
                    t.getRegistrationCode(),
                    t.getEmail(),
                    t.getRoleTitle(),
                    t.getEmploymentType(),
                    t.getCompany().getId(),
                    t.getCompany().getName(),
                    t.isActive(),
                    t.getCreatedAt()
            );
        }
    }

    public record DocumentComplianceItem(
            Long documentId,
            String documentTypeCode,
            String documentTypeName,
            boolean mandatory,
            LocalDate expirationDate,
            ComplianceStatus complianceStatus
    ) {}

    public record TechnicianComplianceSummary(
            TechnicianResponse technician,
            boolean eligibleForFieldVisit,
            long validCount,
            long expiringSoonCount,
            long expiredCount,
            long pendingReviewCount,
            List<DocumentComplianceItem> documents
    ) {}
}
