package com.nicolasribas.wsi.request;

import com.nicolasribas.wsi.request.RequestDtos.DossierCreateRequest;
import com.nicolasribas.wsi.request.RequestDtos.DossierResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dossiers")
@Tag(name = "Client Dossiers", description = "One-click compliance dossier bundling, ZIP download and client dispatch")
public class DossierController {

    private final DossierService service;

    public DossierController(DossierService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST', 'COORDINATOR')")
    @Operation(summary = "Assemble a compliance dossier from verified technician documents")
    public DossierResponse create(@Valid @RequestBody DossierCreateRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve dossier metadata and included documents")
    public DossierResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping(value = "/{id}/download", produces = "application/zip")
    @Operation(summary = "Download the assembled dossier as a ZIP package containing manifest and document summaries")
    public ResponseEntity<byte[]> downloadZip(@PathVariable Long id) {
        DossierResponse meta = service.findById(id);
        byte[] zipBytes = service.generateZipBytes(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/zip"));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(meta.code() + ".zip")
                .build());
        return new ResponseEntity<>(zipBytes, headers, HttpStatus.OK);
    }

    @PostMapping("/{id}/send")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST', 'COORDINATOR')")
    @Operation(summary = "One-click dispatch of the dossier to the client and linked request status update")
    public DossierResponse send(@PathVariable Long id) {
        return service.dispatch(id);
    }
}
