package ru.championship.joinreal.notification.repository;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.championship.joinreal.notification.model.Notification;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findFirstByUserIdAndReadOrderByIdDesc(Long userId, boolean unread);

    Optional<Notification> findFirstByUserIdOrderByIdDesc(Long userId);

    Optional<List<Notification>> findNotificationsByUserIdOrderByIdDesc(Long userId, Limit of);

    Optional<List<Notification>> findNotificationsByUserIdAndReadAndIdLessThanEqualOrderByIdDesc
            (Long userId, boolean b, long id, Limit of);

    Optional<Notification> findByIdAndUserId(long id, long userId);
}