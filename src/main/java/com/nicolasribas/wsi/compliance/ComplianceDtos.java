package com.nicolasribas.wsi.compliance;

import com.nicolasribas.wsi.compliance.ComplianceAlertLog.AlertType;
import com.nicolasribas.wsi.document.ComplianceDocument.ComplianceStatus;
import com.nicolasribas.wsi.document.DocumentType.ResponsibleSector;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ComplianceDtos {

    public record AlertLogResponse(
            Long id,
            Long documentId,
            String documentTypeCode,
            Long technicianId,
            String technicianName,
            ResponsibleSector routedSector,
            String recipientEmail,
            AlertType alertType,
            LocalDate alertDate,
            String message,
            Instant dispatchedAt
    ) {
        public static AlertLogResponse from(ComplianceAlertLog log) {
            return new AlertLogResponse(
                    log.getId(),
                    log.getDocument().getId(),
                    log.getDocument().getDocumentType().getCode(),
                    log.getTechnician().getId(),
                    log.getTechnician().getFullName(),
                    log.getRoutedSector(),
                    log.getRecipientEmail(),
                    log.getAlertType(),
                    log.getAlertDate(),
                    log.getMessage(),
                    log.getDispatchedAt()
            );
        }
    }

    public record AlertCheckRunResponse(
            LocalDate checkedOn,
            int scannedDocuments,
            int newAlertsDispatched,
            Map<ResponsibleSector, Integer> alertsBySector,
            List<AlertLogResponse> alerts
    ) {}

    public record ExpiringDocumentItem(
            Long documentId,
            Long technicianId,
            String technicianName,
            String companyName,
            String documentTypeCode,
            String documentTypeName,
            ResponsibleSector responsibleSector,
            LocalDate expirationDate,
            long daysRemaining,
            ComplianceStatus complianceStatus
    ) {}

    public record ComplianceDashboardResponse(
            long totalActiveTechnicians,
            long compliantTechnicians,
            double complianceRatePercent,
            long validDocuments,
            long expiringSoonDocuments,
            long expiredDocuments,
            long pendingReviewDocuments,
            long openRequests
    ) {}
}
