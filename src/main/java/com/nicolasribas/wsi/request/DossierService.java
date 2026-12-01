package com.nicolasribas.wsi.request;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nicolasribas.wsi.common.exception.BusinessRuleException;
import com.nicolasribas.wsi.common.exception.ResourceNotFoundException;
import com.nicolasribas.wsi.document.ComplianceDocument;
import com.nicolasribas.wsi.document.ComplianceDocument.ComplianceStatus;
import com.nicolasribas.wsi.document.ComplianceDocument.ReviewStatus;
import com.nicolasribas.wsi.document.ComplianceDocumentRepository;
import com.nicolasribas.wsi.notification.NotificationService;
import com.nicolasribas.wsi.organization.Company;
import com.nicolasribas.wsi.organization.CompanyService;
import com.nicolasribas.wsi.organization.Technician;
import com.nicolasribas.wsi.organization.TechnicianService;
import com.nicolasribas.wsi.request.RequestDtos.DossierCreateRequest;
import com.nicolasribas.wsi.request.RequestDtos.DossierResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class DossierService {

    private final DocumentDossierRepository dossierRepository;
    private final ComplianceDocumentRepository documentRepository;
    private final ComplianceRequestRepository requestRepository;
    private final RequestService requestService;
    private final TechnicianService technicianService;
    private final CompanyService companyService;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public DossierService(DocumentDossierRepository dossierRepository,
                          ComplianceDocumentRepository documentRepository,
                          ComplianceRequestRepository requestRepository,
                          RequestService requestService,
                          TechnicianService technicianService,
                          CompanyService companyService,
                          NotificationService notificationService,
                          ObjectMapper objectMapper) {
        this.dossierRepository = dossierRepository;
        this.documentRepository = documentRepository;
        this.requestRepository = requestRepository;
        this.requestService = requestService;
        this.technicianService = technicianService;
        this.companyService = companyService;
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public DossierResponse findById(Long id) {
        return DossierResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public DocumentDossier getEntity(Long id) {
        return dossierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier not found: " + id));
    }

    @Transactional
    public DossierResponse create(DossierCreateRequest dto) {
        Technician technician = technicianService.getEntity(dto.technicianId());
        Company clientCompany = companyService.getEntity(dto.clientCompanyId());
        ComplianceRequest linkedRequest = dto.requestId() != null ? requestService.getEntity(dto.requestId()) : null;

        LocalDate today = LocalDate.now();
        List<ComplianceDocument> selectedDocs;
        if (dto.documentIds() != null && !dto.documentIds().isEmpty()) {
            selectedDocs = documentRepository.findAllById(dto.documentIds());
        } else {
            selectedDocs = documentRepository.findByTechnicianId(technician.getId()).stream()
                    .filter(d -> d.getReviewStatus() == ReviewStatus.APPROVED)
                    .filter(d -> d.resolveComplianceStatus(today) != ComplianceStatus.EXPIRED)
                    .toList();
        }

        if (selectedDocs.isEmpty()) {
            throw new BusinessRuleException("No approved non-expired compliance documents available for technician: "
                    + technician.getFullName());
        }

        for (ComplianceDocument doc : selectedDocs) {
            if (!doc.getTechnician().getId().equals(technician.getId())) {
                throw new BusinessRuleException("Document #" + doc.getId() + " does not belong to technician " + technician.getId());
            }
            if (doc.getReviewStatus() != ReviewStatus.APPROVED || doc.resolveComplianceStatus(today) == ComplianceStatus.EXPIRED) {
                throw new BusinessRuleException("Document " + doc.getDocumentType().getCode()
                        + " is not approved and valid for client dispatch");
            }
        }

        DocumentDossier dossier = new DocumentDossier();
        dossier.setCode("DOS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        dossier.setRequest(linkedRequest);
        dossier.setTechnician(technician);
        dossier.setClientCompany(clientCompany);
        dossier.setRecipientEmail(dto.recipientEmail() != null && !dto.recipientEmail().isBlank()
                ? dto.recipientEmail().trim().toLowerCase()
                : clientCompany.getContactEmail());
        dossier.setStatus(DocumentDossier.Status.READY);
        dossier.setDocuments(selectedDocs);

        if (linkedRequest != null) {
            linkedRequest.setStatus(ComplianceRequest.Status.READY_TO_SEND);
            requestRepository.save(linkedRequest);
        }

        return DossierResponse.from(dossierRepository.save(dossier));
    }

    @Transactional(readOnly = true)
    public byte[] generateZipBytes(Long id) {
        DocumentDossier dossier = getEntity(id);
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {

            Map<String, Object> manifest = new LinkedHashMap<>();
            manifest.put("dossierCode", dossier.getCode());
            manifest.put("technician", dossier.getTechnician().getFullName());
            manifest.put("registrationCode", dossier.getTechnician().getRegistrationCode());
            manifest.put("clientCompany", dossier.getClientCompany().getName());
            manifest.put("generatedAt", Instant.now().toString());
            manifest.put("documentCount", dossier.getDocuments().size());
            manifest.put("documents", dossier.getDocuments().stream().map(d -> Map.of(
                    "code", d.getDocumentType().getCode(),
                    "name", d.getDocumentType().getName(),
                    "documentNumber", d.getDocumentNumber(),
                    "issueDate", d.getIssueDate().toString(),
                    "expirationDate", d.getExpirationDate().toString(),
                    "fileName", d.getFileName()
            )).toList());

            zos.putNextEntry(new ZipEntry("manifest.json"));
            zos.write(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(manifest));
            zos.closeEntry();

            for (ComplianceDocument doc : dossier.getDocuments()) {
                String entryName = "documents/" + doc.getDocumentType().getCode() + "_" + doc.getId() + ".txt";
                String content = """
                        WSI COMPLIANCE CERTIFICATE SUMMARY
                        ==================================
                        Dossier: %s
                        Technician: %s (%s)
                        Document Type: %s - %s
                        Document Number: %s
                        Issue Date: %s
                        Expiration Date: %s
                        Review Status: %s
                        Original File Ref: %s (%s)
                        """.formatted(
                        dossier.getCode(),
                        dossier.getTechnician().getFullName(),
                        dossier.getTechnician().getRegistrationCode(),
                        doc.getDocumentType().getCode(),
                        doc.getDocumentType().getName(),
                        doc.getDocumentNumber(),
                        doc.getIssueDate(),
                        doc.getExpirationDate(),
                        doc.getReviewStatus(),
                        doc.getFileName(),
                        doc.getStorageKey()
                );
                zos.putNextEntry(new ZipEntry(entryName));
                zos.write(content.getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }

            zos.finish();
            return baos.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to package dossier ZIP archive", ex);
        }
    }

    @Transactional
    public DossierResponse dispatch(Long id) {
        DocumentDossier dossier = getEntity(id);
        dossier.setStatus(DocumentDossier.Status.DISPATCHED);
        dossier.setDispatchedAt(Instant.now());

        if (dossier.getRequest() != null) {
            ComplianceRequest req = dossier.getRequest();
            req.setStatus(ComplianceRequest.Status.SENT_TO_CLIENT);
            requestRepository.save(req);
        }

        DocumentDossier saved = dossierRepository.save(dossier);
        notificationService.send(
                saved.getRecipientEmail(),
                "Technician Compliance Dossier " + saved.getCode() + " - " + saved.getTechnician().getFullName(),
                "Compliance dossier containing " + saved.getDocuments().size()
                        + " verified document(s) has been dispatched for " + saved.getClientCompany().getName() + "."
        );
        return DossierResponse.from(saved);
    }
}
