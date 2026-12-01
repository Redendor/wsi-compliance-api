package com.nicolasribas.wsi.document;

import com.nicolasribas.wsi.document.ComplianceDocument.ComplianceStatus;
import com.nicolasribas.wsi.document.DocumentDtos.DocumentRequest;
import com.nicolasribas.wsi.document.DocumentDtos.DocumentResponse;
import com.nicolasribas.wsi.document.DocumentDtos.DocumentReviewRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
@Tag(name = "Compliance Documents", description = "Technician document records, review workflow and automated expiration calculation")
public class DocumentController {

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List compliance documents with optional technician or status filter")
    public List<DocumentResponse> findAll(@RequestParam(required = false) Long technicianId,
                                          @RequestParam(required = false) ComplianceStatus status) {
        return service.findAll(technicianId, status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a technician compliance document")
    public DocumentResponse create(@Valid @RequestBody DocumentRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a compliance document")
    public DocumentResponse update(@PathVariable Long id, @Valid @RequestBody DocumentRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST', 'SAFETY_ANALYST')")
    @Operation(summary = "Approve or reject a submitted compliance document")
    public DocumentResponse review(@PathVariable Long id, @Valid @RequestBody DocumentReviewRequest request) {
        return service.review(id, request);
    }
}
