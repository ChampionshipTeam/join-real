package ru.championship.joinreal.notification.controller;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<Notification> getNotification(@PathVariable(name = "id") long notificationId,
                                                        @RequestParam(defaultValue = "123") String userJWT) {
        Long userId = checkUserForAuthorize(userJWT);

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Notification notification = notificationService.getUserNotification(userId, notificationId);

        return notification != null ? ResponseEntity.ok(notification)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping("{id}/read")
    public ResponseEntity<Notification> readNotification(@PathVariable(name = "id") long notificationId,
                                                         @RequestParam(defaultValue = "123") String userJWT) {
        Long userId = checkUserForAuthorize(userJWT);

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Notification notification = notificationService.markNotificationAsRead(userId, notificationId);

        return notification != null ? ResponseEntity.ok(notification)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping
    public ResponseEntity<List<Notification>> getNotifications(@RequestParam(defaultValue = "false") boolean unread,
                                                               @RequestParam long last,
                                                               @RequestParam(defaultValue = "20") int count,
                                                               @RequestParam(defaultValue = "123") String userJWT) {
        Long userId = checkUserForAuthorize(userJWT);

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<Notification> notifications = notificationService.getUserNotifications(userId, unread, last, count);
        return ResponseEntity.ok(notifications);
    }

    private Long checkUserForAuthorize(String userJWT) {
        long userId = Long.parseLong(userJWT);
        if (userId > 44) {
            log.warn("User with id: {} is unauthorized", userId);
            return null;
        }

        return userId;
    }
}
