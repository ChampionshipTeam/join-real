package ru.championship.joinreal.notification.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.OffsetDateTime;

@Entity
@Table(name = "notifications")
@NoArgsConstructor
@Getter
@ToString
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "user_id", nullable = false)
    private long userId;

    @Column(name = "is_read", nullable = false)
    private boolean isRead;

    @Column(name = "notification_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public Notification(String message, long userId, NotificationType type) {
        this.message = message;
        this.userId = userId;
        this.notificationType = type;
        this.isRead = false;
        this.createdAt = OffsetDateTime.now();
    }

    public void readNotification() {
        this.isRead = true;
    }
}
