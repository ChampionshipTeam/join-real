package ru.championship.joinreal.notification.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.model.Notification;
import ru.championship.joinreal.notification.repository.NotificationRepository;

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
                repository.save(notification);
            } else {
                log.warn("Notification with id {} already 'read'", notificationId);
            }
        }

        return notification;
    }

    public List<Notification> getUserNotifications(Long userId, boolean unread, long last, int count) {

        return repository.findAllNotificationsFromParams(userId, unread, last, count);
    }
}
