package com.nicolasribas.wsi.document;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentTypeRepository extends JpaRepository<DocumentType, Long> {

    boolean existsByCode(String code);
}
