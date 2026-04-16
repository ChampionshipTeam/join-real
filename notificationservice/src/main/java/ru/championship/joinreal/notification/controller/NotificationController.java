package ru.championship.joinreal.notification.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.notification.dto.NotificationResponse;
import ru.championship.joinreal.notification.dto.NotificationsListResponse;
import ru.championship.joinreal.notification.service.NotificationService;

@RestController
@RequestMapping("notifications")
@Validated
@AllArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Get notification by ID",
            description = "Returns a specific notification of the current user. " +
                    "If the notification is not found or does not belong to the user, returns 404."
    )
    @ApiResponse(responseCode = "200", description = "Notification found",
                    content = @Content(schema = @Schema(implementation = NotificationResponse.class)))
    @ApiResponse(responseCode = "404", description = "Notification not found", content = @Content)
    public ResponseEntity<NotificationResponse> getNotification(
            @Parameter(description = "Notification ID", required = true, example = "1")
            @PathVariable(name = "id") long notificationId,
            @AuthenticationPrincipal String userIdFromJWT
    ) {
        long userId = Long.parseLong(userIdFromJWT);
        log.info("Getting notification with id: {} for user with id: {}",
                notificationId, userId);

        NotificationResponse notification = notificationService.getUserNotificationResponse(userId, notificationId);

        return notification != null ? ResponseEntity.ok(notification)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping("{id}/read")
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Mark notification as read",
            description = "Changes the notification status to 'read'. Returns the updated notification."
    )
    @ApiResponse(responseCode = "200", description = "Notification successfully updated",
                    content = @Content(schema = @Schema(implementation = NotificationResponse.class)))
    @ApiResponse(responseCode = "404", description = "Notification not found", content = @Content)
    public ResponseEntity<NotificationResponse> readNotification(
            @Parameter(description = "Notification ID", required = true, example = "1")
            @PathVariable(name = "id") long notificationId,
            @AuthenticationPrincipal String userIdFromJWT
    ) {
        long userId = Long.parseLong(userIdFromJWT);
        log.info("Marking notification with id: {} as 'read' for user with id: {}",
                notificationId, userId);

        NotificationResponse notification = notificationService.markNotificationAsRead(userId, notificationId);

        return notification != null ? ResponseEntity.ok(notification)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(
            summary = "Get notifications list",
            description = "Returns a list of notifications for the current user. " +
                    "Can filter only unread notifications and limit the count."
    )
    @ApiResponse(responseCode = "200", description = "List of notifications",
            content = @Content(schema = @Schema(implementation = NotificationsListResponse.class)))
    public ResponseEntity<NotificationsListResponse> getNotifications(
            @Parameter(description = "Filter only unread notifications", example = "false")
            @RequestParam(defaultValue = "false") boolean unread,
            @Parameter(description = "Maximum number of notifications", example = "20")
            @RequestParam(defaultValue = "20") @Min(1) int count,
            @Parameter(description = "Cursor: last notification ID received (optional)")
            @RequestParam(required = false) @Min(1) Long lastId,
            @AuthenticationPrincipal String userIdFromJWT
    ) {
        long userId = Long.parseLong(userIdFromJWT);
        log.info("Getting notifications for user with id: {} with parameters: unread = {}, count = {}, lastId = {}",
                userId, unread, count, lastId);

        return ResponseEntity.ok(notificationService.getUserNotifications(userId, unread, count, lastId));
    }
}
