package com.nicolasribas.wsi.organization;

import com.nicolasribas.wsi.organization.Company.CompanyType;
import com.nicolasribas.wsi.organization.CompanyDtos.CompanyRequest;
import com.nicolasribas.wsi.organization.CompanyDtos.CompanyResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/companies")
@Tag(name = "Companies", description = "Internal, client and third-party contractor companies")
public class CompanyController {

    private final CompanyService service;

    public CompanyController(CompanyService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List companies (optionally filtered by type)")
    public List<CompanyResponse> findAll(@RequestParam(required = false) CompanyType type) {
        return service.findAll(type);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST')")
    @Operation(summary = "Register a company")
    public CompanyResponse create(@Valid @RequestBody CompanyRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_ANALYST')")
    @Operation(summary = "Update company details")
    public CompanyResponse update(@PathVariable Long id, @Valid @RequestBody CompanyRequest request) {
        return service.update(id, request);
    }
}
