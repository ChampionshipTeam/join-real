package ru.championship.joinreal.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.championship.joinreal.notification.model.Notification;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    @Query(
            value = "SELECT * " +
                    "FROM notifications " +
                    "WHERE user_id = ?1" +
                    " AND is_read = ?2" +
                    " AND id > ?3 " +
                    "LIMIT ?4",
            nativeQuery = true
    )
    List<Notification> findAllNotificationsFromParams(@Param("userId") Long userId,
                                                      @Param("unread") boolean unread,
                                                      @Param("last_notification_id") long last,
                                                      @Param("notification_count") int count);
}