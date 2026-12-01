package com.nicolasribas.wsi.compliance;

import com.nicolasribas.wsi.compliance.ComplianceAlertLog.AlertType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ComplianceAlertLogRepository extends JpaRepository<ComplianceAlertLog, Long> {

    boolean existsByDocumentIdAndAlertTypeAndAlertDate(Long documentId, AlertType alertType, LocalDate alertDate);

    List<ComplianceAlertLog> findAllByOrderByDispatchedAtDesc();
}
