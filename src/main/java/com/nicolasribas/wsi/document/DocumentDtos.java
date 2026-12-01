package com.nicolasribas.wsi.document;

import com.nicolasribas.wsi.document.ComplianceDocument.ComplianceStatus;
import com.nicolasribas.wsi.document.ComplianceDocument.ReviewStatus;
import com.nicolasribas.wsi.document.DocumentType.ResponsibleSector;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;

public class DocumentDtos {

    public record DocumentTypeRequest(
            @NotBlank @Size(max = 40) String code,
            @NotBlank @Size(max = 120) String name,
            @NotNull ResponsibleSector responsibleSector,
            @NotBlank @Email @Size(max = 150) String sectorEmail,
            @Min(1) int validityDays,
            @Min(1) int alertDaysBeforeExpiry,
            boolean mandatory
    ) {}

    public record DocumentTypeResponse(
            Long id,
            String code,
            String name,
            ResponsibleSector responsibleSector,
            String sectorEmail,
            int validityDays,
            int alertDaysBeforeExpiry,
            boolean mandatory,
            Instant createdAt
    ) {
        public static DocumentTypeResponse from(DocumentType dt) {
            return new DocumentTypeResponse(
                    dt.getId(),
                    dt.getCode(),
                    dt.getName(),
                    dt.getResponsibleSector(),
                    dt.getSectorEmail(),
                    dt.getValidityDays(),
                    dt.getAlertDaysBeforeExpiry(),
                    dt.isMandatory(),
                    dt.getCreatedAt()
            );
        }
    }

    public record DocumentRequest(
            @NotNull Long technicianId,
            @NotNull Long documentTypeId,
            @NotBlank @Size(max = 80) String documentNumber,
            @NotNull LocalDate issueDate,
            LocalDate expirationDate,
            @NotBlank @Size(max = 180) String fileName,
            @NotBlank @Size(max = 300) String storageKey
    ) {}

    public record DocumentReviewRequest(
            @NotNull ReviewStatus reviewStatus
    ) {}

    public record DocumentResponse(
            Long id,
            Long technicianId,
            String technicianName,
            Long documentTypeId,
            String documentTypeCode,
            String documentTypeName,
            ResponsibleSector responsibleSector,
            String documentNumber,
            LocalDate issueDate,
            LocalDate expirationDate,
            String fileName,
            String storageKey,
            ReviewStatus reviewStatus,
            ComplianceStatus complianceStatus,
            Instant createdAt
    ) {
        public static DocumentResponse from(ComplianceDocument doc) {
            return new DocumentResponse(
                    doc.getId(),
                    doc.getTechnician().getId(),
                    doc.getTechnician().getFullName(),
                    doc.getDocumentType().getId(),
                    doc.getDocumentType().getCode(),
                    doc.getDocumentType().getName(),
                    doc.getDocumentType().getResponsibleSector(),
                    doc.getDocumentNumber(),
                    doc.getIssueDate(),
                    doc.getExpirationDate(),
                    doc.getFileName(),
                    doc.getStorageKey(),
                    doc.getReviewStatus(),
                    doc.resolveComplianceStatus(LocalDate.now()),
                    doc.getCreatedAt()
            );
        }
    }
}
