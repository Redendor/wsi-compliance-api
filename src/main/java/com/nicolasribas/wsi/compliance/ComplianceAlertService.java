package com.nicolasribas.wsi.compliance;

import com.nicolasribas.wsi.compliance.ComplianceAlertLog.AlertType;
import com.nicolasribas.wsi.compliance.ComplianceDtos.*;
import com.nicolasribas.wsi.document.ComplianceDocument;
import com.nicolasribas.wsi.document.ComplianceDocument.ComplianceStatus;
import com.nicolasribas.wsi.document.ComplianceDocument.ReviewStatus;
import com.nicolasribas.wsi.document.ComplianceDocumentRepository;
import com.nicolasribas.wsi.document.DocumentType;
import com.nicolasribas.wsi.document.DocumentType.ResponsibleSector;
import com.nicolasribas.wsi.notification.NotificationService;
import com.nicolasribas.wsi.organization.Technician;
import com.nicolasribas.wsi.organization.TechnicianRepository;
import com.nicolasribas.wsi.request.ComplianceRequest;
import com.nicolasribas.wsi.request.ComplianceRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ComplianceAlertService {

    private final ComplianceDocumentRepository documentRepository;
    private final ComplianceAlertLogRepository alertLogRepository;
    private final TechnicianRepository technicianRepository;
    private final ComplianceRequestRepository requestRepository;
    private final NotificationService notificationService;

    public ComplianceAlertService(ComplianceDocumentRepository documentRepository,
                                  ComplianceAlertLogRepository alertLogRepository,
                                  TechnicianRepository technicianRepository,
                                  ComplianceRequestRepository requestRepository,
                                  NotificationService notificationService) {
        this.documentRepository = documentRepository;
        this.alertLogRepository = alertLogRepository;
        this.technicianRepository = technicianRepository;
        this.requestRepository = requestRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public AlertCheckRunResponse runExpirationCheckAndRoute() {
        LocalDate today = LocalDate.now();
        List<ComplianceDocument> allDocs = documentRepository.findAll();

        List<AlertLogResponse> dispatched = new ArrayList<>();
        Map<ResponsibleSector, Integer> bySector = new EnumMap<>(ResponsibleSector.class);

        for (ComplianceDocument doc : allDocs) {
            if (!doc.getTechnician().isActive() || doc.getReviewStatus() != ReviewStatus.APPROVED) {
                continue;
            }
            ComplianceStatus status = doc.resolveComplianceStatus(today);
            if (status != ComplianceStatus.EXPIRING_SOON && status != ComplianceStatus.EXPIRED) {
                continue;
            }

            AlertType alertType = status == ComplianceStatus.EXPIRED
                    ? AlertType.EXPIRED
                    : AlertType.EXPIRING_SOON;

            if (alertLogRepository.existsByDocumentIdAndAlertTypeAndAlertDate(doc.getId(), alertType, today)) {
                continue;
            }

            DocumentType dt = doc.getDocumentType();
            Technician tech = doc.getTechnician();
            String msg = String.format("[%s] Technician %s (%s) — Document %s (%s) expires on %s.",
                    alertType.name(),
                    tech.getFullName(),
                    tech.getRegistrationCode(),
                    dt.getCode(),
                    dt.getName(),
                    doc.getExpirationDate());

            ComplianceAlertLog log = new ComplianceAlertLog();
            log.setDocument(doc);
            log.setTechnician(tech);
            log.setRoutedSector(dt.getResponsibleSector());
            log.setRecipientEmail(dt.getSectorEmail());
            log.setAlertType(alertType);
            log.setAlertDate(today);
            log.setMessage(msg);

            ComplianceAlertLog saved = alertLogRepository.save(log);
            notificationService.send(
                    dt.getSectorEmail(),
                    "WSI Compliance Alert [" + dt.getResponsibleSector() + "] - " + dt.getCode(),
                    msg
            );

            bySector.merge(dt.getResponsibleSector(), 1, Integer::sum);
            dispatched.add(AlertLogResponse.from(saved));
        }

        return new AlertCheckRunResponse(today, allDocs.size(), dispatched.size(), bySector, dispatched);
    }

    @Transactional(readOnly = true)
    public List<AlertLogResponse> findAllAlerts() {
        return alertLogRepository.findAllByOrderByDispatchedAtDesc().stream()
                .map(AlertLogResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExpiringDocumentItem> findExpiringDocuments(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(daysAhead);
        return documentRepository.findAll().stream()
                .filter(d -> d.getReviewStatus() == ReviewStatus.APPROVED)
                .filter(d -> !d.getExpirationDate().isAfter(threshold))
                .sorted(Comparator.comparing(ComplianceDocument::getExpirationDate))
                .map(d -> new ExpiringDocumentItem(
                        d.getId(),
                        d.getTechnician().getId(),
                        d.getTechnician().getFullName(),
                        d.getTechnician().getCompany().getName(),
                        d.getDocumentType().getCode(),
                        d.getDocumentType().getName(),
                        d.getDocumentType().getResponsibleSector(),
                        d.getExpirationDate(),
                        ChronoUnit.DAYS.between(today, d.getExpirationDate()),
                        d.resolveComplianceStatus(today)
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public ComplianceDashboardResponse getDashboard() {
        LocalDate today = LocalDate.now();
        List<Technician> activeTechs = technicianRepository.findByActiveTrue();
        List<ComplianceDocument> docs = documentRepository.findAll();

        long validDocs = 0;
        long expiringSoonDocs = 0;
        long expiredDocs = 0;
        long pendingDocs = 0;
        Set<Long> nonCompliantTechIds = new HashSet<>();
        Set<Long> techsWithDocs = new HashSet<>();

        for (ComplianceDocument doc : docs) {
            techsWithDocs.add(doc.getTechnician().getId());
            ComplianceStatus status = doc.resolveComplianceStatus(today);
            switch (status) {
                case VALID -> validDocs++;
                case EXPIRING_SOON -> expiringSoonDocs++;
                case EXPIRED -> {
                    expiredDocs++;
                    if (doc.getDocumentType().isMandatory()) {
                        nonCompliantTechIds.add(doc.getTechnician().getId());
                    }
                }
                case PENDING_REVIEW -> pendingDocs++;
            }
        }

        long totalTechs = activeTechs.size();
        long compliantTechs = activeTechs.stream()
                .filter(t -> techsWithDocs.contains(t.getId()) && !nonCompliantTechIds.contains(t.getId()))
                .count();
        double rate = totalTechs == 0 ? 0.0 : Math.round((compliantTechs * 10000.0) / totalTechs) / 100.0;

        long openRequests = requestRepository.countByStatusIn(EnumSet.of(
                ComplianceRequest.Status.OPEN,
                ComplianceRequest.Status.IN_PROGRESS,
                ComplianceRequest.Status.WAITING_DOCUMENTS,
                ComplianceRequest.Status.READY_TO_SEND
        ));

        return new ComplianceDashboardResponse(
                totalTechs,
                compliantTechs,
                rate,
                validDocs,
                expiringSoonDocs,
                expiredDocs,
                pendingDocs,
                openRequests
        );
    }
}
