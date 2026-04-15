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
                .email(authService.getUserEmail(Long.valueOf(userId)))
                .roles(roles)
                .linkedProviders(authService.getLinkedProviders(Long.valueOf(userId)))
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

    @PutMapping("/email")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Change email", description = "Changes the user's email address")
    @ApiResponse(responseCode = "200", description = "Email changed successfully")
    @ApiResponse(responseCode = "409", description = "Email already taken")
    public ResponseEntity<Void> changeEmail(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody ChangeEmailRequest request
    ) {
        authService.changeEmail(Long.valueOf(userId), request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/password")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Change password", description = "Changes the user's password")
    @ApiResponse(responseCode = "200", description = "Password changed successfully")
    @ApiResponse(responseCode = "400", description = "Old password required")
    @ApiResponse(responseCode = "401", description = "Invalid old password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(Long.valueOf(userId), request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/oauth2/{provider}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Unlink OAuth account", description = "Unlinks a social account from the user's profile")
    @ApiResponse(responseCode = "200", description = "Account unlinked successfully")
    @ApiResponse(responseCode = "400", description = "Cannot unlink the only login method")
    public ResponseEntity<Void> unlinkSocialAccount(
            @AuthenticationPrincipal String userId,
            @PathVariable String provider
    ) {
        authService.unlinkSocialAccount(Long.valueOf(userId), provider);
        return ResponseEntity.ok().build();
    }
}
