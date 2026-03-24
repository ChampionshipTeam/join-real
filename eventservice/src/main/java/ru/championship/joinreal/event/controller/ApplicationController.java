package ru.championship.joinreal.event.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.event.dto.*;
import ru.championship.joinreal.event.service.EventService;

@RestController
@RequestMapping("/application")
@Slf4j
@RequiredArgsConstructor
public class ApplicationController {

    private final EventService eventService;

    @PostMapping("/submit/{eventId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApplicationSubmitResponse> submit(@AuthenticationPrincipal String userId,
                                                            @PathVariable Long eventId) {
        Long applicantId = Long.valueOf(userId);
        log.info("User {} is submitting application to event {}", applicantId, eventId);
        return ResponseEntity.ok(eventService.submitApplication(eventId, applicantId));
    }

    @GetMapping("/event/{eventId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApplicationListResponse> getByEvent(@PathVariable Long eventId) {
        log.info("Fetching applications for event {}", eventId);
        return ResponseEntity.ok(eventService.getApplicationsByEvent(eventId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApplicationDTO> getApplication(@PathVariable Long id) {
        log.info("Fetching application details for id {}", id);
        return ResponseEntity.ok(eventService.getApplication(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> approve(@PathVariable Long id) {
        log.info("Approving application {}", id);
        eventService.approveApplication(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> reject(@PathVariable Long id) {
        log.info("Rejecting application {}", id);
        eventService.rejectApplication(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApplicationListResponse> getMy(@AuthenticationPrincipal String userId,
                                                         @RequestParam(required = false) Long start,
                                                         @RequestParam(defaultValue = "20") Integer count) {
        Long applicantId = Long.valueOf(userId);
        log.info("User {} is fetching their applications (start: {}, count: {})", applicantId, start, count);
        return ResponseEntity.ok(eventService.getMyApplications(applicantId, start, count));
    }
}