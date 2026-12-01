package com.nicolasribas.wsi.document;

import com.nicolasribas.wsi.common.exception.BusinessRuleException;
import com.nicolasribas.wsi.common.exception.ResourceNotFoundException;
import com.nicolasribas.wsi.document.DocumentDtos.DocumentTypeRequest;
import com.nicolasribas.wsi.document.DocumentDtos.DocumentTypeResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DocumentTypeService {

    private final DocumentTypeRepository repository;

    public DocumentTypeService(DocumentTypeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<DocumentTypeResponse> findAll() {
        return repository.findAll().stream().map(DocumentTypeResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DocumentType getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found: " + id));
    }

    @Transactional
    public DocumentTypeResponse create(DocumentTypeRequest request) {
        String code = request.code().trim().toUpperCase();
        if (repository.existsByCode(code)) {
            throw new BusinessRuleException("Document type code already exists: " + code);
        }
        DocumentType dt = new DocumentType();
        applyFields(dt, code, request);
        return DocumentTypeResponse.from(repository.save(dt));
    }

    @Transactional
    public DocumentTypeResponse update(Long id, DocumentTypeRequest request) {
        DocumentType dt = getEntity(id);
        String code = request.code().trim().toUpperCase();
        if (!dt.getCode().equals(code) && repository.existsByCode(code)) {
            throw new BusinessRuleException("Document type code already exists: " + code);
        }
        applyFields(dt, code, request);
        return DocumentTypeResponse.from(repository.save(dt));
    }

    private void applyFields(DocumentType dt, String code, DocumentTypeRequest request) {
        dt.setCode(code);
        dt.setName(request.name().trim());
        dt.setResponsibleSector(request.responsibleSector());
        dt.setSectorEmail(request.sectorEmail().trim().toLowerCase());
        dt.setValidityDays(request.validityDays());
        dt.setAlertDaysBeforeExpiry(request.alertDaysBeforeExpiry());
        dt.setMandatory(request.mandatory());
    }
}
