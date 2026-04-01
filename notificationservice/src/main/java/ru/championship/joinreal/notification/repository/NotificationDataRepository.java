package ru.championship.joinreal.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.championship.joinreal.notification.model.NotificationData;

@Repository
public interface NotificationDataRepository extends JpaRepository<NotificationData, Long> {
}
