package com.nicolasribas.wsi.request;

import com.nicolasribas.wsi.request.ComplianceRequest.Status;
import com.nicolasribas.wsi.request.RequestDtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
@Tag(name = "Compliance Requests", description = "Client visit documentation requests, workflow status and comments")
public class RequestController {

    private final RequestService service;

    public RequestController(RequestService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List compliance requests")
    public List<ComplianceRequestResponse> findAll(@RequestParam(required = false) Status status) {
        return service.findAll(status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Open a new documentation compliance request")
    public ComplianceRequestResponse create(@Valid @RequestBody ComplianceRequestCreate request,
                                            Authentication authentication) {
        return service.create(request, authentication.getName());
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update compliance request workflow status")
    public ComplianceRequestResponse updateStatus(@PathVariable Long id,
                                                  @Valid @RequestBody RequestStatusUpdate request) {
        return service.updateStatus(id, request);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add an audit comment to a compliance request")
    public CommentResponse addComment(@PathVariable Long id,
                                      @Valid @RequestBody CommentCreate request,
                                      Authentication authentication) {
        return service.addComment(id, request, authentication.getName());
    }
}
