package com.nicolasribas.wsi.auth;

import com.nicolasribas.wsi.auth.User.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Set;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record RegisterRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 6, max = 100) String password
    ) {}

    public record UserSummaryResponse(
            Long id,
            String fullName,
            String email,
            Role role,
            String permissionGroupCode,
            Set<String> permissions,
            boolean active,
            Instant createdAt
    ) {
        public static UserSummaryResponse from(User user) {
            return new UserSummaryResponse(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole(),
                    user.getPermissionGroup() != null ? user.getPermissionGroup().getCode() : null,
                    user.getPermissionGroup() != null ? user.getPermissionGroup().getPermissions() : Set.of(),
                    user.isActive(),
                    user.getCreatedAt()
            );
        }
    }

    public record AuthResponse(
            String accessToken,
            String tokenType,
            UserSummaryResponse user
    ) {}
}
