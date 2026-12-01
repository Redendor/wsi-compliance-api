package com.nicolasribas.wsi.request;

import com.nicolasribas.wsi.auth.AuthService;
import com.nicolasribas.wsi.auth.PermissionGroupRepository;
import com.nicolasribas.wsi.common.exception.ResourceNotFoundException;
import com.nicolasribas.wsi.organization.CompanyService;
import com.nicolasribas.wsi.organization.TechnicianService;
import com.nicolasribas.wsi.request.ComplianceRequest.Status;
import com.nicolasribas.wsi.request.RequestDtos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RequestService {

    private final ComplianceRequestRepository requestRepository;
    private final RequestCommentRepository commentRepository;
    private final CompanyService companyService;
    private final TechnicianService technicianService;
    private final AuthService authService;
    private final PermissionGroupRepository groupRepository;

    public RequestService(ComplianceRequestRepository requestRepository,
                          RequestCommentRepository commentRepository,
                          CompanyService companyService,
                          TechnicianService technicianService,
                          AuthService authService,
                          PermissionGroupRepository groupRepository) {
        this.requestRepository = requestRepository;
        this.commentRepository = commentRepository;
        this.companyService = companyService;
        this.technicianService = technicianService;
        this.authService = authService;
        this.groupRepository = groupRepository;
    }

    @Transactional(readOnly = true)
    public List<ComplianceRequestResponse> findAll(Status status) {
        return requestRepository.findAll().stream()
                .filter(r -> status == null || r.getStatus() == status)
                .map(r -> ComplianceRequestResponse.from(
                        r, commentRepository.findByRequestIdOrderByCreatedAtAsc(r.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ComplianceRequest getEntity(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compliance request not found: " + id));
    }

    @Transactional
    public ComplianceRequestResponse create(ComplianceRequestCreate dto, String requesterEmail) {
        ComplianceRequest entity = new ComplianceRequest();
        entity.setProtocolCode("REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        entity.setClientCompany(companyService.getEntity(dto.clientCompanyId()));
        entity.setTechnician(technicianService.getEntity(dto.technicianId()));
        entity.setRequester(authService.getByEmail(requesterEmail));
        if (dto.assignedGroupId() != null) {
            entity.setAssignedGroup(groupRepository.findById(dto.assignedGroupId())
                    .orElseThrow(() -> new ResourceNotFoundException("Permission group not found: " + dto.assignedGroupId())));
        }
        entity.setPriority(dto.priority());
        entity.setDueDate(dto.dueDate());
        entity.setNotes(dto.notes());
        entity.setStatus(Status.OPEN);

        ComplianceRequest saved = requestRepository.save(entity);
        return ComplianceRequestResponse.from(saved, List.of());
    }

    @Transactional
    public ComplianceRequestResponse updateStatus(Long id, RequestStatusUpdate dto) {
        ComplianceRequest entity = getEntity(id);
        entity.setStatus(dto.status());
        ComplianceRequest saved = requestRepository.save(entity);
        return ComplianceRequestResponse.from(saved, commentRepository.findByRequestIdOrderByCreatedAtAsc(id));
    }

    @Transactional
    public CommentResponse addComment(Long requestId, CommentCreate dto, String authorEmail) {
        ComplianceRequest entity = getEntity(requestId);
        RequestComment comment = new RequestComment();
        comment.setRequest(entity);
        comment.setAuthor(authService.getByEmail(authorEmail));
        comment.setMessage(dto.message().trim());
        return CommentResponse.from(commentRepository.save(comment));
    }
}
