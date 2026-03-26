package ru.championship.joinreal.notification.controller;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.championship.joinreal.notification.model.Notification;
import ru.championship.joinreal.notification.service.NotificationService;

import java.util.List;

@RestController
@RequestMapping("notifications")
@AllArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Notification> getNotification(@PathVariable(name = "id") long notificationId,
                                                        @AuthenticationPrincipal String userIdFromJWT) {
        long userId = Long.parseLong(userIdFromJWT);
        log.info("Getting notification with id: {} for user with id: {}",
                notificationId, userId);

        Notification notification = notificationService.getUserNotification(userId, notificationId);

        return notification != null ? ResponseEntity.ok(notification)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping("{id}/read")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Notification> readNotification(@PathVariable(name = "id") long notificationId,
                                                         @AuthenticationPrincipal String userIdFromJWT) {
        long userId = Long.parseLong(userIdFromJWT);
        log.info("Marking notification with id: {} as 'read' for user with id: {}",
                notificationId, userId);

        Notification notification = notificationService.markNotificationAsRead(userId, notificationId);

        return notification != null ? ResponseEntity.ok(notification)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Notification>> getNotifications(@RequestParam(defaultValue = "false") boolean unread,
                                                               @RequestParam(defaultValue = "20") int count,
                                                               @AuthenticationPrincipal String userIdFromJWT) {
        long userId = Long.parseLong(userIdFromJWT);
        log.info("Getting notifications for user with id: {} with parameters: unread = {}, count = {}",
                userId, unread, count);

        List<Notification> notifications = notificationService.getUserNotifications(userId, unread, 1, count);
        return ResponseEntity.ok(notifications);
    }
}
