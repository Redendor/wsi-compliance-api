package com.nicolasribas.wsi.organization;

import com.nicolasribas.wsi.common.exception.BusinessRuleException;
import com.nicolasribas.wsi.common.exception.ResourceNotFoundException;
import com.nicolasribas.wsi.organization.Company.CompanyType;
import com.nicolasribas.wsi.organization.CompanyDtos.CompanyRequest;
import com.nicolasribas.wsi.organization.CompanyDtos.CompanyResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanyService {

    private final CompanyRepository repository;

    public CompanyService(CompanyRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> findAll(CompanyType type) {
        List<Company> list = type != null ? repository.findByType(type) : repository.findAll();
        return list.stream().map(CompanyResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Company getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
    }

    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        String taxId = request.taxId().trim();
        if (repository.existsByTaxId(taxId)) {
            throw new BusinessRuleException("Company tax ID already registered: " + taxId);
        }
        Company company = new Company();
        company.setName(request.name().trim());
        company.setTaxId(taxId);
        company.setType(request.type());
        company.setContactEmail(request.contactEmail().trim().toLowerCase());
        company.setActive(request.active() == null || request.active());
        return CompanyResponse.from(repository.save(company));
    }

    @Transactional
    public CompanyResponse update(Long id, CompanyRequest request) {
        Company company = getEntity(id);
        String taxId = request.taxId().trim();
        if (!company.getTaxId().equals(taxId) && repository.existsByTaxId(taxId)) {
            throw new BusinessRuleException("Company tax ID already registered: " + taxId);
        }
        company.setName(request.name().trim());
        company.setTaxId(taxId);
        company.setType(request.type());
        company.setContactEmail(request.contactEmail().trim().toLowerCase());
        if (request.active() != null) {
            company.setActive(request.active());
        }
        return CompanyResponse.from(repository.save(company));
    }
}
