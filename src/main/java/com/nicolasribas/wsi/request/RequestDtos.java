package com.nicolasribas.wsi.request;

import com.nicolasribas.wsi.request.ComplianceRequest.Priority;
import com.nicolasribas.wsi.request.ComplianceRequest.Status;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class RequestDtos {

    public record ComplianceRequestCreate(
            @NotNull Long clientCompanyId,
            @NotNull Long technicianId,
            Long assignedGroupId,
            @NotNull Priority priority,
            LocalDate dueDate,
            @Size(max = 500) String notes
    ) {}

    public record RequestStatusUpdate(
            @NotNull Status status
    ) {}

    public record CommentCreate(
            @NotBlank @Size(max = 500) String message
    ) {}

    public record CommentResponse(
            Long id,
            String authorName,
            String message,
            Instant createdAt
    ) {
        public static CommentResponse from(RequestComment c) {
            return new CommentResponse(c.getId(), c.getAuthor().getFullName(), c.getMessage(), c.getCreatedAt());
        }
    }

    public record ComplianceRequestResponse(
            Long id,
            String protocolCode,
            Long clientCompanyId,
            String clientCompanyName,
            Long technicianId,
            String technicianName,
            String requesterName,
            String assignedGroupCode,
            Status status,
            Priority priority,
            LocalDate dueDate,
            String notes,
            Instant createdAt,
            List<CommentResponse> comments
    ) {
        public static ComplianceRequestResponse from(ComplianceRequest r, List<RequestComment> comments) {
            return new ComplianceRequestResponse(
                    r.getId(),
                    r.getProtocolCode(),
                    r.getClientCompany().getId(),
                    r.getClientCompany().getName(),
                    r.getTechnician().getId(),
                    r.getTechnician().getFullName(),
                    r.getRequester().getFullName(),
                    r.getAssignedGroup() != null ? r.getAssignedGroup().getCode() : null,
                    r.getStatus(),
                    r.getPriority(),
                    r.getDueDate(),
                    r.getNotes(),
                    r.getCreatedAt(),
                    comments.stream().map(CommentResponse::from).toList()
            );
        }
    }

    public record DossierCreateRequest(
            Long requestId,
            @NotNull Long technicianId,
            @NotNull Long clientCompanyId,
            @Email @Size(max = 150) String recipientEmail,
            List<Long> documentIds
    ) {}

    public record DossierDocumentSummary(
            Long documentId,
            String documentTypeCode,
            String documentTypeName,
            String documentNumber,
            LocalDate expirationDate,
            String fileName
    ) {}

    public record DossierResponse(
            Long id,
            String code,
            Long requestId,
            Long technicianId,
            String technicianName,
            Long clientCompanyId,
            String clientCompanyName,
            String recipientEmail,
            DocumentDossier.Status status,
            Instant dispatchedAt,
            Instant createdAt,
            List<DossierDocumentSummary> documents
    ) {
        public static DossierResponse from(DocumentDossier dossier) {
            return new DossierResponse(
                    dossier.getId(),
                    dossier.getCode(),
                    dossier.getRequest() != null ? dossier.getRequest().getId() : null,
                    dossier.getTechnician().getId(),
                    dossier.getTechnician().getFullName(),
                    dossier.getClientCompany().getId(),
                    dossier.getClientCompany().getName(),
                    dossier.getRecipientEmail(),
                    dossier.getStatus(),
                    dossier.getDispatchedAt(),
                    dossier.getCreatedAt(),
                    dossier.getDocuments().stream()
                            .map(d -> new DossierDocumentSummary(
                                    d.getId(),
                                    d.getDocumentType().getCode(),
                                    d.getDocumentType().getName(),
                                    d.getDocumentNumber(),
                                    d.getExpirationDate(),
                                    d.getFileName()))
                            .toList()
            );
        }
    }
}
