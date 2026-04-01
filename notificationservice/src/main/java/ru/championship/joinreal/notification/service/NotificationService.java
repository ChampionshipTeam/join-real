package ru.championship.joinreal.notification.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import ru.championship.joinreal.notification.NotificationMapper;
import ru.championship.joinreal.notification.dto.ApplicationMessageDTO;
import ru.championship.joinreal.notification.dto.EventMessageDTO;
import ru.championship.joinreal.notification.dto.NotificationResponse;
import ru.championship.joinreal.notification.model.Notification;
import ru.championship.joinreal.notification.model.NotificationData;
import ru.championship.joinreal.notification.model.NotificationType;
import ru.championship.joinreal.notification.repository.NotificationDataRepository;
import ru.championship.joinreal.notification.repository.NotificationRepository;

import java.time.ZoneOffset;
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

    public List<NotificationResponse> getUserNotifications(Long userId, boolean unread, int count) {
        if (unread) {
            return getAllUserUnreadNotifications(userId, count);
        }

        return getAllUserNotifications(userId, count);
    }

    private List<NotificationResponse> getAllUserUnreadNotifications(long userId, int count) {
        Notification findingNotification = notificationRepository
                .findFirstByUserIdAndIsReadOrderByIdAsc(userId, false)
                        .orElse(null);

        if (findingNotification != null) {
            List<Notification> findingNotifications =
                    notificationRepository.findNotificationsByUserIdAndIsReadAndIdGreaterThanEqualOrderByIdAsc(userId, false,
                    findingNotification.getId(), Limit.of(count)).orElse(new LinkedList<>());

            return findingNotifications.stream().map(mapper::toResponse).toList();
        }

        log.info("User with id: {} hasn't unread notifications", userId);
        return new LinkedList<>();
    }

    private List<NotificationResponse> getAllUserNotifications(long userId, int count) {
        Notification findingNotification = notificationRepository.findFirstByUserIdOrderByIdAsc(userId).orElse(null);

        if (findingNotification != null) {
            List<Notification> findingNotifications = notificationRepository
                    .findNotificationsByUserIdOrderByIdAsc(userId, Limit.of(count)).orElse(new LinkedList<>());

            return findingNotifications.stream().map(mapper::toResponse).toList();
        }

        log.info("User with id: {} hasn't notifications yet", userId);
        return new LinkedList<>();
    }

    public void handleApplicationType(String key, ApplicationMessageDTO applicationMessage) {
        NotificationType notificationType = getStatusFromKey(key);

        switch (notificationType) {
            case PENDING_APPLICATION -> {
                makeNotificationFromApplication(applicationMessage, applicationMessage.getOwnerId(),
                        notificationType);

                makeNotificationFromApplication(applicationMessage, applicationMessage.getEventOwnerId(),
                        notificationType);
            }

            case APPROVED_APPLICATION, REJECTED_APPLICATION ->
                makeNotificationFromApplication(applicationMessage, applicationMessage.getOwnerId(),
                        notificationType);

        }
    }

    private NotificationType getStatusFromKey(String key) {
        return NotificationType.fromStatusString(key.split("_")[0]);
    }

    private void makeNotificationFromApplication(ApplicationMessageDTO applicationMessage, long ownerId,
                                                 NotificationType notificationType) {
        NotificationData data = notificationDataRepository.save(
                new NotificationData(
                applicationMessage.getEventId(),
                applicationMessage.getEventName(),
                (applicationMessage.getReason() != null && !applicationMessage.getReason().trim().isEmpty()) ?
                        applicationMessage.getReason().trim() :
                        null
        ));

        Notification notification = new Notification(
                ownerId,
                notificationType,
                applicationMessage.getCreatedAt().atOffset(ZoneOffset.UTC),
                data
        );

        notificationRepository.save(notification);
    }

    public void handleEventType(String key, EventMessageDTO eventMessage) {
        NotificationType notificationType = getStatusFromKey(key);
        makeNotificationFromEvent(eventMessage, notificationType);
    }

    private void  makeNotificationFromEvent(EventMessageDTO eventMessage, NotificationType notificationType) {
        NotificationData data = notificationDataRepository.save(
                new NotificationData(
                eventMessage.getEventId(),
                eventMessage.getEventName(),
                null
        ));

        Notification notification = new Notification(
                eventMessage.getOwnerId(),
                notificationType,
                eventMessage.getCreatedAt().atOffset(ZoneOffset.UTC),
                data
        );

        notificationRepository.save(notification);
    }
}
