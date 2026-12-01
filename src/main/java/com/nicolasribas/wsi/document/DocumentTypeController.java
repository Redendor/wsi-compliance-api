package com.nicolasribas.wsi.document;

import com.nicolasribas.wsi.document.DocumentDtos.DocumentTypeRequest;
import com.nicolasribas.wsi.document.DocumentDtos.DocumentTypeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/document-types")
@Tag(name = "Document Types", description = "Catalog of required documents, validity windows and responsible routing sectors")
public class DocumentTypeController {

    private final DocumentTypeService service;

    public DocumentTypeController(DocumentTypeService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List document types")
    public List<DocumentTypeResponse> findAll() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST', 'SAFETY_ANALYST')")
    @Operation(summary = "Create a document type with responsible sector routing")
    public DocumentTypeResponse create(@Valid @RequestBody DocumentTypeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST', 'SAFETY_ANALYST')")
    @Operation(summary = "Update a document type")
    public DocumentTypeResponse update(@PathVariable Long id, @Valid @RequestBody DocumentTypeRequest request) {
        return service.update(id, request);
    }
}
