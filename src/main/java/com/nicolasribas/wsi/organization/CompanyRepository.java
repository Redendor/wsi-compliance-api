package com.nicolasribas.wsi.organization;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    boolean existsByTaxId(String taxId);

    List<Company> findByType(Company.CompanyType type);
}
