package com.nicolasribas.wsi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nicolasribas.wsi.auth.User;
import com.nicolasribas.wsi.auth.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WsiApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;

    @BeforeEach
    void setupAdmin() throws Exception {
        if (userRepository.findByEmail("admin.test@wsi.local").isEmpty()) {
            User admin = new User();
            admin.setFullName("WSI Admin Test");
            admin.setEmail("admin.test@wsi.local");
            admin.setPasswordHash(passwordEncoder.encode("secret123"));
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
        }
        adminToken = authenticate("admin.test@wsi.local", "secret123");
    }

    @Test
    void shouldManageComplianceAlertsRoutingDossierZipOneClickDispatchAndScheduling() throws Exception {
        // 1. Register client and internal companies
        long clientId = createCompany("Client Energy Corp", "10.000.000/0001-10", "CLIENT", "gate@client-energy.local");
        long internalId = createCompany("Service Engineering Corp", "20.000.000/0001-20", "INTERNAL", "ops@service-eng.local");

        // 2. Register technician
        long techId = createTechnician("Gabriel Souza", "TEC-900", "gabriel@service-eng.local", "Field Specialist", "INTERNAL", internalId);

        // 3. Create DocumentTypes routed to different sectors (LABORATORY_MEDICAL & WORKPLACE_SAFETY)
        long asoTypeId = createDocumentType("ASO", "Occupational Health Exam", "LABORATORY_MEDICAL", "lab@wsi-test.local");
        long nr35TypeId = createDocumentType("NR-35", "Work at Height Training", "WORKPLACE_SAFETY", "safety@wsi-test.local");

        LocalDate today = LocalDate.now();

        // 4. Create one EXPIRING_SOON document (NR-35, expires in 10 days), one EXPIRED document (ASO, expired 2 days ago), and one VALID document
        long nr35DocId = createAndApproveDoc(techId, nr35TypeId, "NR35-100", today.minusMonths(11), today.plusDays(10), "nr35.pdf");
        long asoExpiredDocId = createAndApproveDoc(techId, asoTypeId, "ASO-OLD", today.minusMonths(12), today.minusDays(2), "aso-old.pdf");

        // 5. Run compliance scan and verify sector routing + same-day deduplication
        mockMvc.perform(post("/api/v1/compliance/run-check")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scannedDocuments", is(2)))
                .andExpect(jsonPath("$.newAlertsDispatched", is(2)))
                .andExpect(jsonPath("$.alertsBySector.LABORATORY_MEDICAL", is(1)))
                .andExpect(jsonPath("$.alertsBySector.WORKPLACE_SAFETY", is(1)));

        // Re-running on the same day must deduplicate alerts (0 new)
        mockMvc.perform(post("/api/v1/compliance/run-check")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.newAlertsDispatched", is(0)));

        // 6. Schedule technician before ASO renewal -> complianceVerified must be false
        long serviceOrderId = createServiceOrder("OS-TEST-01", clientId, today.plusDays(1), today.plusDays(2));
        String scheduleBody = """
                {
                  "technicianId": %d,
                  "scheduledStart": "%s",
                  "scheduledEnd": "%s",
                  "notes": "Initial check"
                }
                """.formatted(techId, LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(4));

        mockMvc.perform(post("/api/v1/service-orders/{id}/schedules", serviceOrderId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.complianceVerified", is(false)));

        // 7. Create a compliance request and assemble dossier with the valid NR-35 document
        String reqBody = """
                {
                  "clientCompanyId": %d,
                  "technicianId": %d,
                  "priority": "HIGH",
                  "dueDate": "%s",
                  "notes": "Need valid NR-35 dossier"
                }
                """.formatted(clientId, techId, today.plusDays(2));
        MvcResult reqRes = mockMvc.perform(post("/api/v1/requests")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reqBody))
                .andExpect(status().isCreated())
                .andReturn();
        long requestId = objectMapper.readTree(reqRes.getResponse().getContentAsString()).get("id").asLong();

        String dossierBody = """
                {
                  "requestId": %d,
                  "technicianId": %d,
                  "clientCompanyId": %d,
                  "documentIds": [%d]
                }
                """.formatted(requestId, techId, clientId, nr35DocId);
        MvcResult dossierRes = mockMvc.perform(post("/api/v1/dossiers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dossierBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("READY")))
                .andReturn();
        long dossierId = objectMapper.readTree(dossierRes.getResponse().getContentAsString()).get("id").asLong();

        // 8. Download ZIP and inspect entries
        byte[] zipBytes = mockMvc.perform(get("/api/v1/dossiers/{id}/download", dossierId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/zip"))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        Set<String> entryNames = new HashSet<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                entryNames.add(entry.getName());
            }
        }
        assertTrue(entryNames.contains("manifest.json"));
        assertTrue(entryNames.stream().anyMatch(name -> name.startsWith("documents/NR-35_")));

        // 9. One-click dispatch updates dossier and linked request status
        mockMvc.perform(post("/api/v1/dossiers/{id}/send", dossierId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DISPATCHED")));

        mockMvc.perform(get("/api/v1/requests")
                        .param("status", "SENT_TO_CLIENT")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(1)));

        // 10. Dashboard KPIs reflect the current document state
        mockMvc.perform(get("/api/v1/compliance/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalActiveTechnicians", is(1)))
                .andExpect(jsonPath("$.expiringSoonDocuments", is(1)))
                .andExpect(jsonPath("$.expiredDocuments", is(1)));
    }

    private long createCompany(String name, String taxId, String type, String email) throws Exception {
        String body = """
                {
                  "name": "%s",
                  "taxId": "%s",
                  "type": "%s",
                  "contactEmail": "%s"
                }
                """.formatted(name, taxId, type, email);
        MvcResult res = mockMvc.perform(post("/api/v1/companies")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createTechnician(String name, String code, String email, String role, String empType, long companyId) throws Exception {
        String body = """
                {
                  "fullName": "%s",
                  "registrationCode": "%s",
                  "email": "%s",
                  "roleTitle": "%s",
                  "employmentType": "%s",
                  "companyId": %d
                }
                """.formatted(name, code, email, role, empType, companyId);
        MvcResult res = mockMvc.perform(post("/api/v1/technicians")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createDocumentType(String code, String name, String sector, String sectorEmail) throws Exception {
        String body = """
                {
                  "code": "%s",
                  "name": "%s",
                  "responsibleSector": "%s",
                  "sectorEmail": "%s",
                  "validityDays": 365,
                  "alertDaysBeforeExpiry": 30,
                  "mandatory": true
                }
                """.formatted(code, name, sector, sectorEmail);
        MvcResult res = mockMvc.perform(post("/api/v1/document-types")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createAndApproveDoc(long techId, long typeId, String docNum, LocalDate issue, LocalDate expiry, String fileName) throws Exception {
        String body = """
                {
                  "technicianId": %d,
                  "documentTypeId": %d,
                  "documentNumber": "%s",
                  "issueDate": "%s",
                  "expirationDate": "%s",
                  "fileName": "%s",
                  "storageKey": "test/%s"
                }
                """.formatted(techId, typeId, docNum, issue, expiry, fileName, fileName);
        MvcResult res = mockMvc.perform(post("/api/v1/documents")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        long docId = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/v1/documents/{id}/review", docId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reviewStatus\":\"APPROVED\"}"))
                .andExpect(status().isOk());
        return docId;
    }

    private long createServiceOrder(String code, long clientId, LocalDate start, LocalDate end) throws Exception {
        String body = """
                {
                  "orderCode": "%s",
                  "clientCompanyId": %d,
                  "description": "Routine inspection",
                  "priority": "MEDIUM",
                  "startDate": "%s",
                  "endDate": "%s"
                }
                """.formatted(code, clientId, start, end);
        MvcResult res = mockMvc.perform(post("/api/v1/service-orders")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private String authenticate(String email, String password) throws Exception {
        String loginBody = """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(email, password);
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
        return node.get("accessToken").asText();
    }
}
