package ru.championship.joinreal.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.user.dto.UserDTO;
import ru.championship.joinreal.user.dto.UserRequest;
import ru.championship.joinreal.user.service.UserService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/user")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "Endpoints for managing and viewing user profiles")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get current user profile", description = "Returns the full profile of the currently authenticated user")
    @ApiResponse(responseCode = "200", description = "Profile found")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<UserDTO> getMe(@AuthenticationPrincipal String userId) {
        log.info("Fetching current user profile for userId: {}", userId);
        return userService.getUser(Long.valueOf(userId))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Update current user profile", description = "Performs a full update of the current user's profile")
    @ApiResponse(responseCode = "200", description = "Profile successfully updated")
    @ApiResponse(responseCode = "400", description = "Validation error or invalid status change")
    @ApiResponse(responseCode = "409", description = "Nickname already taken")
    public ResponseEntity<UserDTO> updateMe(@AuthenticationPrincipal String userId, @Valid @RequestBody UserRequest userRequest) {
        log.info("Updating current user profile for userId: {}", userId);
        return userService.updateUser(Long.valueOf(userId), userRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/me")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Partial update current user profile", description = "Updates only the fields provided in the request body")
    @ApiResponse(responseCode = "200", description = "Profile successfully patched")
    public ResponseEntity<UserDTO> patchMe(@AuthenticationPrincipal String userId, @Valid @RequestBody UserRequest userRequest) {
        log.info("Patching current user profile for userId: {}", userId);
        return userService.patchUser(Long.valueOf(userId), userRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('INTERNAL')")
    @Operation(summary = "Create user profile (Internal)", description = "Creates a new user profile. Accessible only by internal system service")
    @ApiResponse(responseCode = "200", description = "User successfully created")
    @ApiResponse(responseCode = "409", description = "Nickname already taken")
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody @NotNull UserRequest userRequest) {
        log.info("Creating user: {}", userRequest.getNickname());
        return ResponseEntity.ok(userService.createUser(userRequest));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user profile by ID", description = "Returns a user profile. Sensitive data is masked for non-owners")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id, @AuthenticationPrincipal String currentUserId) {
        log.info("Fetching user profile for id: {}. Current requester userId: {}", id, currentUserId);
        boolean fullProfile = isInternal() || (currentUserId != null && id.toString().equals(currentUserId));
        return userService.getUser(id, fullProfile)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('INTERNAL') or (hasRole('USER') and #id.toString() == authentication.principal)")
    @Operation(summary = "Update user profile by ID", description = "Full update of a user profile by ID. Restricted to owner or internal system")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest userRequest) {
        log.info("Updating user with id: {}", id);
        return userService.updateUser(id, userRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('INTERNAL') or (hasRole('USER') and #id.toString() == authentication.principal)")
    @Operation(summary = "Partial update user profile by ID", description = "Partial update of a user profile by ID. Restricted to owner or internal system")
    public ResponseEntity<UserDTO> patchUser(@PathVariable Long id, @Valid @RequestBody UserRequest userRequest) {
        log.info("Patching user with id: {}", id);
        return userService.patchUser(id, userRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private boolean isInternal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INTERNAL"));
    }
}
