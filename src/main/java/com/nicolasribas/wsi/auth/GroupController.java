package com.nicolasribas.wsi.auth;

import com.nicolasribas.wsi.auth.GroupDtos.GroupRequest;
import com.nicolasribas.wsi.auth.GroupDtos.GroupResponse;
import com.nicolasribas.wsi.common.exception.BusinessRuleException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/groups")
@Tag(name = "RBAC Groups", description = "Permission groups and granular compliance permissions")
public class GroupController {

    private final PermissionGroupRepository repository;

    public GroupController(PermissionGroupRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    @Operation(summary = "List permission groups")
    public List<GroupResponse> findAll() {
        return repository.findAll().stream().map(GroupResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Operation(summary = "Create a new RBAC permission group")
    public GroupResponse create(@Valid @RequestBody GroupRequest request) {
        String code = request.code().trim().toUpperCase();
        if (repository.existsByCode(code)) {
            throw new BusinessRuleException("Permission group code already exists: " + code);
        }
        PermissionGroup group = new PermissionGroup();
        group.setCode(code);
        group.setName(request.name().trim());
        group.setDescription(request.description());
        group.setPermissions(request.permissions().stream()
                .map(p -> p.trim().toUpperCase())
                .collect(Collectors.toSet()));
        return GroupResponse.from(repository.save(group));
    }
}
