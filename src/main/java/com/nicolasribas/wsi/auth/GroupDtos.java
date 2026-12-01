package com.nicolasribas.wsi.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Set;

public class GroupDtos {

    public record GroupRequest(
            @NotBlank @Size(max = 40) String code,
            @NotBlank @Size(max = 100) String name,
            @Size(max = 250) String description,
            @NotEmpty Set<@NotBlank String> permissions
    ) {}

    public record GroupResponse(
            Long id,
            String code,
            String name,
            String description,
            Set<String> permissions,
            Instant createdAt
    ) {
        public static GroupResponse from(PermissionGroup g) {
            return new GroupResponse(
                    g.getId(),
                    g.getCode(),
                    g.getName(),
                    g.getDescription(),
                    g.getPermissions(),
                    g.getCreatedAt()
            );
        }
    }
}
