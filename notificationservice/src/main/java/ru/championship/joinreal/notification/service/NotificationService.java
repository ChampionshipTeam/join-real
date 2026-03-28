package ru.championship.joinreal.notification.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.model.Notification;
import ru.championship.joinreal.notification.repository.NotificationRepository;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository repository;

    public Notification getUserNotification(long userId, long notificationId) {
        Optional<Notification> notification = repository.findById(notificationId);

        if (notification.isEmpty()) {
            log.warn("Notification with id={} doesn't exists", notificationId);
            return null;
        }

        Notification foundNotification = notification.get();

        if (foundNotification.getUserId() == userId) {
            log.info("Get notification with id={} :{}", notificationId, notification.get());
            return foundNotification;
        }

        log.warn("Userid in request and actual userId doesn't match");
        return null;
    }

    @Transactional
    public Notification markNotificationAsRead(long userId, long notificationId) {
        Notification notification = getUserNotification(userId, notificationId);

        if (notification != null) {
            if (!notification.isRead()) {
                log.info("Notification with id: {} mark as 'read'", notificationId);
                notification.readNotification();
            } else {
                log.warn("Notification with id {} already 'read'", notificationId);
            }
        }

        return notification;
    }

    public List<Notification> getUserNotifications(Long userId, boolean unread, int count) {
        if (unread) {
            return getAllUserUnreadNotifications(userId, count);
        }

        return getAllUserNotifications(userId, count);
    }

    private List<Notification> getAllUserUnreadNotifications(long userId, int count) {
        Notification findingNotification = repository
                .findFirstByUserIdAndIsReadOrderByIdAsc(userId, false)
                        .orElse(null);

        if (findingNotification != null) {
            return repository.findNotificationsByUserIdAndIsReadAndIdGreaterThanEqualOrderByIdAsc(userId, false,
                    findingNotification.getId(), Limit.of(count)).orElse(new LinkedList<>());
        }

        log.info("User with id: {} hasn't unread notifications", userId);
        return new LinkedList<>();
    }

    private List<Notification> getAllUserNotifications(long userId, int count) {
        Notification findingNotification = repository.findFirstByUserIdOrderByIdAsc(userId).orElse(null);

        if (findingNotification != null) {
            return repository.findNotificationsByUserIdOrderByIdAsc(userId, Limit.of(count)).orElse(null);
        }

        log.info("User with id: {} hasn't notifications yet", userId);
        return new LinkedList<>();
    }
}
