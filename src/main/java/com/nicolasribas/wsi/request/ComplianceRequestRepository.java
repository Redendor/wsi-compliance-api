package com.nicolasribas.wsi.request;

import com.nicolasribas.wsi.request.ComplianceRequest.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;

public interface ComplianceRequestRepository extends JpaRepository<ComplianceRequest, Long> {

    long countByStatusIn(Collection<Status> statuses);
}
