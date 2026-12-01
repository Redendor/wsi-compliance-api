package com.nicolasribas.wsi.document;

import com.nicolasribas.wsi.common.exception.BusinessRuleException;
import com.nicolasribas.wsi.common.exception.ResourceNotFoundException;
import com.nicolasribas.wsi.document.ComplianceDocument.ComplianceStatus;
import com.nicolasribas.wsi.document.ComplianceDocument.ReviewStatus;
import com.nicolasribas.wsi.document.DocumentDtos.DocumentRequest;
import com.nicolasribas.wsi.document.DocumentDtos.DocumentResponse;
import com.nicolasribas.wsi.document.DocumentDtos.DocumentReviewRequest;
import com.nicolasribas.wsi.organization.Technician;
import com.nicolasribas.wsi.organization.TechnicianService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DocumentService {

    private final ComplianceDocumentRepository repository;
    private final TechnicianService technicianService;
    private final DocumentTypeService documentTypeService;

    public DocumentService(ComplianceDocumentRepository repository,
                           TechnicianService technicianService,
                           DocumentTypeService documentTypeService) {
        this.repository = repository;
        this.technicianService = technicianService;
        this.documentTypeService = documentTypeService;
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> findAll(Long technicianId, ComplianceStatus complianceStatus) {
        LocalDate today = LocalDate.now();
        return repository.findAll().stream()
                .filter(d -> technicianId == null || d.getTechnician().getId().equals(technicianId))
                .filter(d -> complianceStatus == null || d.resolveComplianceStatus(today) == complianceStatus)
                .map(DocumentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ComplianceDocument getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compliance document not found: " + id));
    }

    @Transactional
    public DocumentResponse create(DocumentRequest request) {
        Technician technician = technicianService.getEntity(request.technicianId());
        DocumentType docType = documentTypeService.getEntity(request.documentTypeId());

        LocalDate expiration = request.expirationDate() != null
                ? request.expirationDate()
                : request.issueDate().plusDays(docType.getValidityDays());

        if (expiration.isBefore(request.issueDate())) {
            throw new BusinessRuleException("Expiration date cannot precede issue date");
        }

        ComplianceDocument doc = new ComplianceDocument();
        doc.setTechnician(technician);
        doc.setDocumentType(docType);
        doc.setDocumentNumber(request.documentNumber().trim());
        doc.setIssueDate(request.issueDate());
        doc.setExpirationDate(expiration);
        doc.setFileName(request.fileName().trim());
        doc.setStorageKey(request.storageKey().trim());
        doc.setReviewStatus(ReviewStatus.PENDING_REVIEW);
        return DocumentResponse.from(repository.save(doc));
    }

    @Transactional
    public DocumentResponse update(Long id, DocumentRequest request) {
        ComplianceDocument doc = getEntity(id);
        Technician technician = technicianService.getEntity(request.technicianId());
        DocumentType docType = documentTypeService.getEntity(request.documentTypeId());
        LocalDate expiration = request.expirationDate() != null
                ? request.expirationDate()
                : request.issueDate().plusDays(docType.getValidityDays());

        if (expiration.isBefore(request.issueDate())) {
            throw new BusinessRuleException("Expiration date cannot precede issue date");
        }

        doc.setTechnician(technician);
        doc.setDocumentType(docType);
        doc.setDocumentNumber(request.documentNumber().trim());
        doc.setIssueDate(request.issueDate());
        doc.setExpirationDate(expiration);
        doc.setFileName(request.fileName().trim());
        doc.setStorageKey(request.storageKey().trim());
        return DocumentResponse.from(repository.save(doc));
    }

    @Transactional
    public DocumentResponse review(Long id, DocumentReviewRequest request) {
        ComplianceDocument doc = getEntity(id);
        doc.setReviewStatus(request.reviewStatus());
        return DocumentResponse.from(repository.save(doc));
    }
}
