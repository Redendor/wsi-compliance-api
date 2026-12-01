package com.nicolasribas.wsi.compliance;

import com.nicolasribas.wsi.document.ComplianceDocument;
import com.nicolasribas.wsi.document.DocumentType.ResponsibleSector;
import com.nicolasribas.wsi.organization.Technician;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "compliance_alert_logs")
public class ComplianceAlertLog {

    public enum AlertType {
        EXPIRING_SOON,
        EXPIRED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id", nullable = false)
    private ComplianceDocument document;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technician_id", nullable = false)
    private Technician technician;

    @Enumerated(EnumType.STRING)
    @Column(name = "routed_sector", nullable = false, length = 40)
    private ResponsibleSector routedSector;

    @Column(name = "recipient_email", nullable = false, length = 150)
    private String recipientEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "alert_type", nullable = false, length = 30)
    private AlertType alertType;

    @Column(name = "alert_date", nullable = false)
    private LocalDate alertDate;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "dispatched_at", nullable = false, updatable = false)
    private Instant dispatchedAt = Instant.now();

    public Long getId() { return id; }
    public ComplianceDocument getDocument() { return document; }
    public void setDocument(ComplianceDocument document) { this.document = document; }
    public Technician getTechnician() { return technician; }
    public void setTechnician(Technician technician) { this.technician = technician; }
    public ResponsibleSector getRoutedSector() { return routedSector; }
    public void setRoutedSector(ResponsibleSector routedSector) { this.routedSector = routedSector; }
    public String getRecipientEmail() { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }
    public AlertType getAlertType() { return alertType; }
    public void setAlertType(AlertType alertType) { this.alertType = alertType; }
    public LocalDate getAlertDate() { return alertDate; }
    public void setAlertDate(LocalDate alertDate) { this.alertDate = alertDate; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Instant getDispatchedAt() { return dispatchedAt; }
}
