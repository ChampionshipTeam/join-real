package ru.championship.joinreal.notification.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.model.Notification;
import ru.championship.joinreal.notification.repository.NotificationRepository;

import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository repository;

    public Notification getUserNotification(long userId, long notificationId) {
        Optional<Notification> notification = repository.findById(notificationId);

        if (notification.isPresent() && notification.get().getUserId() == userId) {
            log.info("Get notification with id={} :{}", notificationId, notification.get());
            return notification.get();
        }

        log.error("Notification with id={} doesn't exists", notificationId);
        return null;
    }
}
