package com.nicolasribas.wsi.organization;

import com.nicolasribas.wsi.common.exception.BusinessRuleException;
import com.nicolasribas.wsi.common.exception.ResourceNotFoundException;
import com.nicolasribas.wsi.document.ComplianceDocument;
import com.nicolasribas.wsi.document.ComplianceDocument.ComplianceStatus;
import com.nicolasribas.wsi.document.ComplianceDocumentRepository;
import com.nicolasribas.wsi.organization.TechnicianDtos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TechnicianService {

    private final TechnicianRepository technicianRepository;
    private final CompanyService companyService;
    private final ComplianceDocumentRepository documentRepository;

    public TechnicianService(TechnicianRepository technicianRepository,
                             CompanyService companyService,
                             ComplianceDocumentRepository documentRepository) {
        this.technicianRepository = technicianRepository;
        this.companyService = companyService;
        this.documentRepository = documentRepository;
    }

    @Transactional(readOnly = true)
    public List<TechnicianResponse> findAll() {
        return technicianRepository.findAll().stream().map(TechnicianResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Technician getEntity(Long id) {
        return technicianRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found: " + id));
    }

    @Transactional(readOnly = true)
    public TechnicianComplianceSummary getComplianceSummary(Long id) {
        Technician technician = getEntity(id);
        LocalDate today = LocalDate.now();
        List<ComplianceDocument> docs = documentRepository.findByTechnicianId(id);

        long valid = 0;
        long expiringSoon = 0;
        long expired = 0;
        long pending = 0;
        boolean hasExpiredMandatory = false;

        List<DocumentComplianceItem> items = new java.util.ArrayList<>();
        for (ComplianceDocument doc : docs) {
            ComplianceStatus status = doc.resolveComplianceStatus(today);
            switch (status) {
                case VALID -> valid++;
                case EXPIRING_SOON -> expiringSoon++;
                case EXPIRED -> {
                    expired++;
                    if (doc.getDocumentType().isMandatory()) {
                        hasExpiredMandatory = true;
                    }
                }
                case PENDING_REVIEW -> pending++;
            }
            items.add(new DocumentComplianceItem(
                    doc.getId(),
                    doc.getDocumentType().getCode(),
                    doc.getDocumentType().getName(),
                    doc.getDocumentType().isMandatory(),
                    doc.getExpirationDate(),
                    status
            ));
        }

        boolean eligible = technician.isActive() && !docs.isEmpty() && !hasExpiredMandatory;
        return new TechnicianComplianceSummary(
                TechnicianResponse.from(technician),
                eligible,
                valid,
                expiringSoon,
                expired,
                pending,
                items
        );
    }

    @Transactional
    public TechnicianResponse create(TechnicianRequest request) {
        String code = request.registrationCode().trim().toUpperCase();
        if (technicianRepository.existsByRegistrationCode(code)) {
            throw new BusinessRuleException("Technician registration code already exists: " + code);
        }
        Technician tech = new Technician();
        applyFields(tech, code, request);
        return TechnicianResponse.from(technicianRepository.save(tech));
    }

    @Transactional
    public TechnicianResponse update(Long id, TechnicianRequest request) {
        Technician tech = getEntity(id);
        String code = request.registrationCode().trim().toUpperCase();
        if (!tech.getRegistrationCode().equals(code) && technicianRepository.existsByRegistrationCode(code)) {
            throw new BusinessRuleException("Technician registration code already exists: " + code);
        }
        applyFields(tech, code, request);
        return TechnicianResponse.from(technicianRepository.save(tech));
    }

    private void applyFields(Technician tech, String code, TechnicianRequest request) {
        tech.setFullName(request.fullName().trim());
        tech.setRegistrationCode(code);
        tech.setEmail(request.email().trim().toLowerCase());
        tech.setRoleTitle(request.roleTitle().trim());
        tech.setEmploymentType(request.employmentType());
        tech.setCompany(companyService.getEntity(request.companyId()));
        if (request.active() != null) {
            tech.setActive(request.active());
        }
    }
}
