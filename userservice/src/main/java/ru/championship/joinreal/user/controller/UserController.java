package ru.championship.joinreal.user.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.user.dto.UserDTO;
import ru.championship.joinreal.user.dto.UserRequest;
import ru.championship.joinreal.user.service.UserService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/user")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserDTO> getMe(@AuthenticationPrincipal String userId) {
        log.info("Fetching current user profile for userId: {}", userId);
        return userService.getUser(Long.valueOf(userId))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserDTO> updateMe(@AuthenticationPrincipal String userId, @Valid @RequestBody UserRequest userRequest) {
        if (userRequest.getAccessStatus() != null) {
            return ResponseEntity.badRequest().build();
        }
        log.info("Updating current user profile for userId: {}", userId);
        return userService.updateUser(Long.valueOf(userId), userRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserDTO> patchMe(@AuthenticationPrincipal String userId, @Valid @RequestBody UserRequest userRequest) {
        if (userRequest.getAccessStatus() != null) {
            return ResponseEntity.badRequest().build();
        }
        log.info("Patching current user profile for userId: {}", userId);
        return userService.patchUser(Long.valueOf(userId), userRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('INTERNAL')")
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody @NotNull UserRequest userRequest) {
        log.info("Creating user: {}", userRequest.getNickname());
        return ResponseEntity.ok(userService.createUser(userRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id, @AuthenticationPrincipal String currentUserId) {
        log.info("Fetching user profile for id: {}. Current requester userId: {}", id, currentUserId);
        boolean fullProfile = isInternal() || (currentUserId != null && id.toString().equals(currentUserId));
        return userService.getUser(id, fullProfile)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('INTERNAL') or (hasRole('USER') and #id.toString() == authentication.principal)")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest userRequest) {
        if (!isInternal() && userRequest.getAccessStatus() != null) {
            return ResponseEntity.badRequest().build();
        }
        log.info("Updating user with id: {}", id);
        return userService.updateUser(id, userRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('INTERNAL') or (hasRole('USER') and #id.toString() == authentication.principal)")
    public ResponseEntity<UserDTO> patchUser(@PathVariable Long id, @Valid @RequestBody UserRequest userRequest) {
        if (!isInternal() && userRequest.getAccessStatus() != null) {
            return ResponseEntity.badRequest().build();
        }
        log.info("Patching user with id: {}", id);
        return userService.patchUser(id, userRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private boolean isInternal() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INTERNAL"));
    }
}
