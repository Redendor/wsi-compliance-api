package com.nicolasribas.wsi.auth;

import com.nicolasribas.wsi.auth.AuthDtos.AuthResponse;
import com.nicolasribas.wsi.auth.AuthDtos.LoginRequest;
import com.nicolasribas.wsi.auth.AuthDtos.RegisterRequest;
import com.nicolasribas.wsi.auth.AuthDtos.UserSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "JWT authentication and current user RBAC profile")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and retrieve a JWT token")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new coordinator account")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Get the authenticated user and permissions")
    public UserSummaryResponse me(Authentication authentication) {
        return authService.currentUser(authentication.getName());
    }
}
