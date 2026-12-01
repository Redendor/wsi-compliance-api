package com.nicolasribas.wsi.document;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "document_types")
public class DocumentType {

    public enum ResponsibleSector {
        LABORATORY_MEDICAL,
        WORKPLACE_SAFETY,
        HR_ADMIN,
        TECHNICAL_CERTIFICATION
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "responsible_sector", nullable = false, length = 40)
    private ResponsibleSector responsibleSector;

    @Column(name = "sector_email", nullable = false, length = 150)
    private String sectorEmail;

    @Column(name = "validity_days", nullable = false)
    private int validityDays;

    @Column(name = "alert_days_before_expiry", nullable = false)
    private int alertDaysBeforeExpiry = 30;

    @Column(nullable = false)
    private boolean mandatory = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ResponsibleSector getResponsibleSector() { return responsibleSector; }
    public void setResponsibleSector(ResponsibleSector responsibleSector) { this.responsibleSector = responsibleSector; }
    public String getSectorEmail() { return sectorEmail; }
    public void setSectorEmail(String sectorEmail) { this.sectorEmail = sectorEmail; }
    public int getValidityDays() { return validityDays; }
    public void setValidityDays(int validityDays) { this.validityDays = validityDays; }
    public int getAlertDaysBeforeExpiry() { return alertDaysBeforeExpiry; }
    public void setAlertDaysBeforeExpiry(int alertDaysBeforeExpiry) { this.alertDaysBeforeExpiry = alertDaysBeforeExpiry; }
    public boolean isMandatory() { return mandatory; }
    public void setMandatory(boolean mandatory) { this.mandatory = mandatory; }
    public Instant getCreatedAt() { return createdAt; }
}
