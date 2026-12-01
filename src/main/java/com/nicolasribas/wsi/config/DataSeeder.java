package com.nicolasribas.wsi.config;

import com.nicolasribas.wsi.auth.PermissionGroup;
import com.nicolasribas.wsi.auth.PermissionGroupRepository;
import com.nicolasribas.wsi.auth.User;
import com.nicolasribas.wsi.auth.UserRepository;
import com.nicolasribas.wsi.document.ComplianceDocument;
import com.nicolasribas.wsi.document.ComplianceDocument.ReviewStatus;
import com.nicolasribas.wsi.document.ComplianceDocumentRepository;
import com.nicolasribas.wsi.document.DocumentType;
import com.nicolasribas.wsi.document.DocumentType.ResponsibleSector;
import com.nicolasribas.wsi.document.DocumentTypeRepository;
import com.nicolasribas.wsi.job.ServiceOrder;
import com.nicolasribas.wsi.job.ServiceOrderRepository;
import com.nicolasribas.wsi.organization.Company;
import com.nicolasribas.wsi.organization.Company.CompanyType;
import com.nicolasribas.wsi.organization.CompanyRepository;
import com.nicolasribas.wsi.organization.Technician;
import com.nicolasribas.wsi.organization.Technician.EmploymentType;
import com.nicolasribas.wsi.organization.TechnicianRepository;
import com.nicolasribas.wsi.request.ComplianceRequest;
import com.nicolasribas.wsi.request.ComplianceRequestRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Set;

@Configuration
@Profile("dev")
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder {

    @Bean
    CommandLineRunner seedWsiData(PermissionGroupRepository groupRepo,
                                  UserRepository userRepo,
                                  CompanyRepository companyRepo,
                                  TechnicianRepository technicianRepo,
                                  DocumentTypeRepository docTypeRepo,
                                  ComplianceDocumentRepository docRepo,
                                  ComplianceRequestRepository requestRepo,
                                  ServiceOrderRepository serviceOrderRepo,
                                  PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepo.count() > 0) return;

            PermissionGroup hrGroup = new PermissionGroup();
            hrGroup.setCode("HR_COMPLIANCE");
            hrGroup.setName("HR & Compliance Operations");
            hrGroup.setDescription("Manages technician onboarding, document review and client dossier dispatch");
            hrGroup.setPermissions(Set.of("DOCS_REVIEW", "DOSSIER_DISPATCH", "ALERTS_RUN"));
            groupRepo.save(hrGroup);

            User admin = new User();
            admin.setFullName("WSI Compliance Admin");
            admin.setEmail("admin@wsi-demo.local");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            admin.setPermissionGroup(hrGroup);
            userRepo.save(admin);

            User hrAnalyst = new User();
            hrAnalyst.setFullName("Camila HR Analyst");
            hrAnalyst.setEmail("hr@wsi-demo.local");
            hrAnalyst.setPasswordHash(passwordEncoder.encode("hr1234"));
            hrAnalyst.setRole(User.Role.HR_ANALYST);
            hrAnalyst.setPermissionGroup(hrGroup);
            userRepo.save(hrAnalyst);

            Company internal = new Company();
            internal.setName("Industrial Services Corp");
            internal.setTaxId("11.111.111/0001-01");
            internal.setType(CompanyType.INTERNAL);
            internal.setContactEmail("operations@industrial-demo.local");
            companyRepo.save(internal);

            Company client = new Company();
            client.setName("Horizon Energy Plant S.A.");
            client.setTaxId("22.222.222/0001-02");
            client.setType(CompanyType.CLIENT);
            client.setContactEmail("gatehouse@horizon-client.local");
            companyRepo.save(client);

            Company partner = new Company();
            partner.setName("Apex Field Contractors Ltda");
            partner.setTaxId("33.333.333/0001-03");
            partner.setType(CompanyType.THIRD_PARTY);
            partner.setContactEmail("compliance@apex-contractor.local");
            companyRepo.save(partner);

            Technician tech1 = new Technician();
            tech1.setFullName("Rafael Mendes");
            tech1.setRegistrationCode("TEC-1001");
            tech1.setEmail("rafael.mendes@industrial-demo.local");
            tech1.setRoleTitle("Senior Field Engineer");
            tech1.setEmploymentType(EmploymentType.INTERNAL);
            tech1.setCompany(internal);
            technicianRepo.save(tech1);

            Technician tech2 = new Technician();
            tech2.setFullName("Bruno Costa");
            tech2.setRegistrationCode("TEC-2002");
            tech2.setEmail("bruno.costa@apex-contractor.local");
            tech2.setRoleTitle("High Voltage Technician");
            tech2.setEmploymentType(EmploymentType.THIRD_PARTY);
            tech2.setCompany(partner);
            technicianRepo.save(tech2);

            DocumentType aso = new DocumentType();
            aso.setCode("ASO");
            aso.setName("Occupational Health Certificate (ASO)");
            aso.setResponsibleSector(ResponsibleSector.LABORATORY_MEDICAL);
            aso.setSectorEmail("occupational-lab@wsi-demo.local");
            aso.setValidityDays(365);
            aso.setAlertDaysBeforeExpiry(30);
            aso.setMandatory(true);
            docTypeRepo.save(aso);

            DocumentType nr10 = new DocumentType();
            nr10.setCode("NR-10");
            nr10.setName("Electrical Safety Certification (NR-10)");
            nr10.setResponsibleSector(ResponsibleSector.WORKPLACE_SAFETY);
            nr10.setSectorEmail("workplace-safety@wsi-demo.local");
            nr10.setValidityDays(730);
            nr10.setAlertDaysBeforeExpiry(30);
            nr10.setMandatory(true);
            docTypeRepo.save(nr10);

            LocalDate today = LocalDate.now();

            ComplianceDocument doc1 = new ComplianceDocument();
            doc1.setTechnician(tech1);
            doc1.setDocumentType(aso);
            doc1.setDocumentNumber("ASO-2026-001");
            doc1.setIssueDate(today.minusMonths(2));
            doc1.setExpirationDate(today.plusMonths(10));
            doc1.setFileName("rafael-aso.pdf");
            doc1.setStorageKey("docs/tec-1001/aso.pdf");
            doc1.setReviewStatus(ReviewStatus.APPROVED);
            docRepo.save(doc1);

            ComplianceDocument doc2 = new ComplianceDocument();
            doc2.setTechnician(tech1);
            doc2.setDocumentType(nr10);
            doc2.setDocumentNumber("NR10-2026-099");
            doc2.setIssueDate(today.minusMonths(23));
            doc2.setExpirationDate(today.plusDays(15));
            doc2.setFileName("rafael-nr10.pdf");
            doc2.setStorageKey("docs/tec-1001/nr10.pdf");
            doc2.setReviewStatus(ReviewStatus.APPROVED);
            docRepo.save(doc2);

            ComplianceDocument doc3 = new ComplianceDocument();
            doc3.setTechnician(tech2);
            doc3.setDocumentType(aso);
            doc3.setDocumentNumber("ASO-2025-882");
            doc3.setIssueDate(today.minusMonths(13));
            doc3.setExpirationDate(today.minusDays(5));
            doc3.setFileName("bruno-aso.pdf");
            doc3.setStorageKey("docs/tec-2002/aso.pdf");
            doc3.setReviewStatus(ReviewStatus.APPROVED);
            docRepo.save(doc3);

            ComplianceRequest req = new ComplianceRequest();
            req.setProtocolCode("REQ-2026-001");
            req.setClientCompany(client);
            req.setTechnician(tech1);
            req.setRequester(hrAnalyst);
            req.setAssignedGroup(hrGroup);
            req.setStatus(ComplianceRequest.Status.IN_PROGRESS);
            req.setPriority(ComplianceRequest.Priority.HIGH);
            req.setDueDate(today.plusDays(5));
            req.setNotes("Scheduled substation inspection visit — client requires full dossier.");
            requestRepo.save(req);

            ServiceOrder so = new ServiceOrder();
            so.setOrderCode("OS-2026-501");
            so.setClientCompany(client);
            so.setDescription("Turbine generator commissioning and thermal inspection");
            so.setPriority(ServiceOrder.Priority.HIGH);
            so.setStatus(ServiceOrder.Status.PLANNED);
            so.setStartDate(today.plusDays(3));
            so.setEndDate(today.plusDays(5));
            serviceOrderRepo.save(so);
        };
    }
}
