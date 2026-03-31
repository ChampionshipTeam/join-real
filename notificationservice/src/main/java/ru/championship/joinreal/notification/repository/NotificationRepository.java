package ru.championship.joinreal.notification.repository;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.championship.joinreal.notification.model.Notification;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findFirstByUserIdAndIsReadOrderByIdAsc(Long userId, boolean unread);

    Optional<Notification> findFirstByUserIdOrderByIdAsc(Long userId);

    Optional<List<Notification>> findNotificationsByUserIdOrderByIdAsc(Long userId, Limit of);

    Optional<List<Notification>> findNotificationsByUserIdAndIsReadAndIdGreaterThanEqualOrderByIdAsc
            (Long userId, boolean b, long id, Limit of);

    Optional<Notification> findByIdAndUserId(long id, long userId);
}