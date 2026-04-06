package ru.championship.joinreal.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.auth.dto.*;
import ru.championship.joinreal.auth.service.AuthService;

import java.util.List;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user authentication, registration and token management")
public class AuthController {

    private final AuthService authService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get current authentication info", description = "Returns user ID and assigned roles from the JWT token")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved auth info")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public ResponseEntity<AuthInfoResponse> getMe(
            @AuthenticationPrincipal String userId,
            Authentication authentication
    ) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return ResponseEntity.ok(AuthInfoResponse.builder()
                .userId(Long.valueOf(userId))
                .roles(roles)
                .build());
    }

    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticates user and returns access and refresh tokens")
    @ApiResponse(responseCode = "200", description = "Login successful")
    @ApiResponse(responseCode = "401", description = "Invalid login or password")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "Register user", description = "Creates a new user profile and returns access and refresh tokens")
    @ApiResponse(responseCode = "200", description = "Registration successful")
    @ApiResponse(responseCode = "409", description = "User with this email already exists")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        try {
            return ResponseEntity.ok(authService.register(request));
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(AuthController.class).error("Registration error: ", e);
            throw e;
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh tokens", description = "Issues new access and refresh tokens using a valid refresh token")
    @ApiResponse(responseCode = "200", description = "Tokens refreshed successfully")
    @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }
}
