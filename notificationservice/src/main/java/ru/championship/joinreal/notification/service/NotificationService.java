package ru.championship.joinreal.notification.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.dto.ApplicationMessageDTO;
import ru.championship.joinreal.notification.dto.EventMessageDTO;
import ru.championship.joinreal.notification.model.Notification;
import ru.championship.joinreal.notification.model.NotificationType;
import ru.championship.joinreal.notification.repository.NotificationRepository;

import java.time.ZoneOffset;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository repository;

    public Notification getUserNotification(long userId, long notificationId) {
        Optional<Notification> notification = repository.findByIdAndUserId(notificationId, userId);

        if (notification.isEmpty()) {
            log.warn("Notification with id={} for user with id={} doesn't exists", notificationId, userId);
            return null;
        }

        Notification foundNotification = notification.get();

        log.info("Get notification with id={} :{}", notificationId, notification.get());
        return foundNotification;
    }

    @Transactional
    public Notification markNotificationAsRead(long userId, long notificationId) {
        Notification notification = getUserNotification(userId, notificationId);

        if (notification != null) {
            if (!notification.isRead()) {
                log.info("Notification with id: {} mark as 'read'", notificationId);
                notification.setRead(true);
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

    public void handleApplicationType(ApplicationMessageDTO applicationMessage) {
        NotificationType notificationType = NotificationType.fromStatusString(applicationMessage.getStatus());

        switch (notificationType) {
            case PENDING_APPLICATION -> {
                String messageForParticipant = "Ваша заявка на событие '" + applicationMessage.getEventName() +
                        "' находится на рассмотрении";
                makeNotificationFromApplication(applicationMessage, applicationMessage.getOwnerId(),
                        notificationType, messageForParticipant);

                String messageForEventOwner = "На ваше событие '" + applicationMessage.getEventName() + "' поступила новая заявка " +
                        getApplicationIdFromMessageId(applicationMessage.getId());
                makeNotificationFromApplication(applicationMessage, applicationMessage.getEventOwnerId(),
                        notificationType, messageForEventOwner);
            }

            case APPROVED_APPLICATION -> {
                String message = "Ваша заявка на событие '" + applicationMessage.getEventName() + "' была принята!";
                makeNotificationFromApplication(applicationMessage, applicationMessage.getOwnerId(),
                        notificationType, message);
            }

            case REJECTED_APPLICATION -> {
                String message = "Ваша заявка на событие '" + applicationMessage.getEventName() +
                        "' была отклонена по причине: " +
                        applicationMessage.getReason();
                makeNotificationFromApplication(applicationMessage, applicationMessage.getOwnerId(),
                        notificationType, message);
            }
        }
    }

    private void makeNotificationFromApplication(ApplicationMessageDTO applicationMessage, long ownerId,
                                                 NotificationType notificationType, String message) {
        Notification notification = new Notification(
                message,
                ownerId,
                notificationType,
                applicationMessage.getCreatedAt().atOffset(ZoneOffset.UTC)
        );

        repository.save(notification);
    }

    private long getApplicationIdFromMessageId(String messageId) {
        return Long.parseLong(messageId.split("_")[1]);
    }

    public void handleEventType(EventMessageDTO eventMessage) {
        NotificationType notificationType = NotificationType.fromStatusString(eventMessage.getStatus());

        switch (notificationType) {
            case OPEN_EVENT -> {
                String message = "Ваше событие '" + eventMessage.getEventName() + "' успешно создано!";
                makeNotificationFromEvent(eventMessage, notificationType, message);
            }

            case CLOSED_EVENT -> {
                String message = "Ваше событие '" + eventMessage.getEventName() +
                        "' закрыто по истечению срока проведения>!";
                makeNotificationFromEvent(eventMessage, notificationType, message);
            }

            case CANCELLED_EVENT -> {
                String message = "Ваше событие '" + eventMessage.getEventName() + "' отменено!";
                makeNotificationFromEvent(eventMessage, notificationType, message);
            }

            case SUSPENDED_EVENT -> {
                String message = "Ваше событие '" + eventMessage.getEventName() + "' приостановлено!";
                makeNotificationFromEvent(eventMessage, notificationType, message);
            }
        }
    }

    private void  makeNotificationFromEvent(EventMessageDTO eventMessage, NotificationType notificationType,
                                            String message) {
        Notification notification = new Notification(
                message,
                eventMessage.getOwnerId(),
                notificationType,
                eventMessage.getCreatedAt().atOffset(ZoneOffset.UTC)
        );

        repository.save(notification);
    }
}
