package ru.championship.joinreal.notification.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.dto.*;
import ru.championship.joinreal.notification.mapper.NotificationMapper;
import ru.championship.joinreal.notification.model.Notification;
import ru.championship.joinreal.notification.model.NotificationData;
import ru.championship.joinreal.notification.model.NotificationType;
import ru.championship.joinreal.notification.repository.NotificationDataRepository;
import ru.championship.joinreal.notification.repository.NotificationRepository;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationDataRepository notificationDataRepository;
    private final NotificationMapper mapper;

    public NotificationResponse getUserNotificationResponse(long userId, long notificationId) {
        return mapper.toResponse(getUserNotification(userId, notificationId));
    }

    private Notification getUserNotification(long userId, long notificationId) {
        Optional<Notification> notification = notificationRepository.findByIdAndUserId(notificationId, userId);

        if (notification.isEmpty()) {
            log.warn("Notification with id={} for user with id={} doesn't exists", notificationId, userId);
            return null;
        }

        Notification foundNotification = notification.get();

        log.info("Get notification with id={} :{}", notificationId, notification.get());

        return foundNotification;
    }

    @Transactional
    public NotificationResponse markNotificationAsRead(long userId, long notificationId) {
        Notification notification = getUserNotification(userId, notificationId);

        if (notification != null) {
            if (!notification.isRead()) {
                log.info("Notification with id: {} mark as 'read'", notificationId);
                notification.setRead(true);
            } else {
                log.warn("Notification with id {} already 'read'", notificationId);
            }
        }

        return mapper.toResponse(notification);
    }

    public NotificationsListResponse getUserNotifications(Long userId, boolean unread, int count, Long lastId) {
        if (unread) {
            return getAllUserUnreadNotifications(userId, count, lastId);
        }

        return getAllUserNotifications(userId, count, lastId);
    }

    private NotificationsListResponse getAllUserUnreadNotifications(long userId, int count, Long lastId) {
        List<Notification> notifications;
        int limit = count + 1;

        if (lastId == null) {
            notifications = notificationRepository
                    .findAllByUserIdAndReadOrderByIdDesc(userId, false, Limit.of(limit))
                    .orElse(new LinkedList<>());
        } else {
            notifications = notificationRepository
                    .findAllByUserIdAndReadAndIdLessThanOrderByIdDesc(userId, false, lastId, Limit.of(limit))
                    .orElse(new LinkedList<>());
        }

        if (notifications.isEmpty()) {
            log.info("User with id: {} hasn't unread notifications", userId);
        }

        return new NotificationsListResponse(notifications.stream().map(mapper::toResponse).limit(count).toList(),
                                     notifications.size() == limit) ;
    }

    private NotificationsListResponse getAllUserNotifications(long userId, int count, Long lastId) {
        List<Notification> notifications;
        int limit = count + 1;

        if (lastId == null) {
            notifications = notificationRepository
                    .findAllByUserIdOrderByIdDesc(userId, Limit.of(limit))
                    .orElse(new LinkedList<>());
        } else {
            notifications = notificationRepository
                    .findAllByUserIdAndIdLessThanOrderByIdDesc(userId, lastId, Limit.of(limit))
                    .orElse(new LinkedList<>());
        }

        if (notifications.isEmpty()) {
            log.info("User with id: {} hasn't notifications yet", userId);
        }

        return new NotificationsListResponse(notifications.stream().map(mapper::toResponse).limit(count).toList(),
                                             notifications.size() == limit);
    }

    public void handleApplicationType(String key, ApplicationMessageDTO applicationMessage) {
        NotificationType notificationType = getStatusFromKey(key);
        saveNotificationForApplication(applicationMessage, notificationType);
    }

    private NotificationType getStatusFromKey(String key) {
        return NotificationType.fromStatusString(key.split("_")[0]);
    }

    private void saveNotificationForApplication(ApplicationMessageDTO applicationMessage,
                                                NotificationType notificationType) {
        NotificationData data = notificationDataRepository.save(
                NotificationData.builder()
                        .eventId(applicationMessage.getEventId())
                        .eventName(applicationMessage.getEventName())
                        .comment((applicationMessage.getComment() != null && !applicationMessage
                                .getComment().trim().isEmpty()) ?
                                applicationMessage.getComment().trim() :
                                null)
                        .build()
        );

        Notification notification = new Notification(
                applicationMessage.getOwnerId(),
                notificationType,
                applicationMessage.getCreatedAt(),
                data
        );

        notificationRepository.save(notification);
    }

    public void handleEventType(String key, EventMessageDTO eventMessage) {
        NotificationType notificationType = getStatusFromKey(key);
        saveNotificationForEvent(eventMessage, notificationType);
    }

    private void saveNotificationForEvent(EventMessageDTO eventMessage, NotificationType notificationType) {
        NotificationData data = notificationDataRepository.save(
                NotificationData.builder()
                        .eventId(eventMessage.getEventId())
                        .eventName(eventMessage.getEventName())
                        .relatedUserId(eventMessage.getOwnerId())
                        .build()
        );

        Notification notification = new Notification(
                eventMessage.getSubscriberId(),
                notificationType,
                eventMessage.getCreatedAt(),
                data
        );

        notificationRepository.save(notification);
    }

    public void handleSubscription(String key, SubscriptionMessageDTO subscriptionMessage) {
        NotificationType notificationType = getStatusFromKey(key);
        saveNotificationForSubscription(subscriptionMessage, notificationType);
    }

    private void saveNotificationForSubscription(SubscriptionMessageDTO subscriptionMessage,
                                                 NotificationType notificationType) {
        NotificationData data = notificationDataRepository.save(
                NotificationData
                        .builder()
                        .relatedUserId(subscriptionMessage.getSubscriberId())
                        .build()
        );

        Notification notification = new Notification(
                subscriptionMessage.getCreatorId(),
                notificationType,
                subscriptionMessage.getCreatedAt(),
                data
        );

        notificationRepository.save(notification);
    }

}
