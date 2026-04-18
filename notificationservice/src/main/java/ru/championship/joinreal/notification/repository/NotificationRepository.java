package ru.championship.joinreal.notification.repository;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.championship.joinreal.notification.model.Notification;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findAllByUserIdOrderByIdDesc(Long userId, Limit of);

    List<Notification> findAllByUserIdAndReadOrderByIdDesc
            (Long userId, boolean b, Limit of);

    Optional<Notification> findByIdAndUserId(long id, long userId);

    List<Notification> findAllByUserIdAndIdLessThanOrderByIdDesc(long userId, long lastId,
                                                                 Limit limit);
    List<Notification> findAllByUserIdAndReadAndIdLessThanOrderByIdDesc(long userId, boolean read,
                                                                        long lastId, Limit limit);
}