package com.nicolasribas.wsi.request;

import com.nicolasribas.wsi.auth.PermissionGroup;
import com.nicolasribas.wsi.auth.User;
import com.nicolasribas.wsi.organization.Company;
import com.nicolasribas.wsi.organization.Technician;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "compliance_requests")
public class ComplianceRequest {

    public enum Status {
        OPEN,
        IN_PROGRESS,
        WAITING_DOCUMENTS,
        READY_TO_SEND,
        SENT_TO_CLIENT,
        CLOSED
    }

    public enum Priority {
        LOW,
        MEDIUM,
        HIGH,
        URGENT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "protocol_code", nullable = false, unique = true, length = 40)
    private String protocolCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_company_id", nullable = false)
    private Company clientCompany;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technician_id", nullable = false)
    private Technician technician;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_group_id")
    private PermissionGroup assignedGroup;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Status status = Status.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority = Priority.MEDIUM;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getProtocolCode() { return protocolCode; }
    public void setProtocolCode(String protocolCode) { this.protocolCode = protocolCode; }
    public Company getClientCompany() { return clientCompany; }
    public void setClientCompany(Company clientCompany) { this.clientCompany = clientCompany; }
    public Technician getTechnician() { return technician; }
    public void setTechnician(Technician technician) { this.technician = technician; }
    public User getRequester() { return requester; }
    public void setRequester(User requester) { this.requester = requester; }
    public PermissionGroup getAssignedGroup() { return assignedGroup; }
    public void setAssignedGroup(PermissionGroup assignedGroup) { this.assignedGroup = assignedGroup; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Instant getCreatedAt() { return createdAt; }
}
