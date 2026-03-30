package ru.championship.joinreal.notification.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "notifications")
@NoArgsConstructor(force = true)
@RequiredArgsConstructor
@Getter
@ToString
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "message", nullable = false)
    private final String message;

    @Column(name = "user_id", nullable = false)
    private final long userId;

    @Column(name = "is_read", nullable = false)
    @Setter
    private boolean isRead;

    @Column(name = "notification_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private final NotificationType notificationType;

    @Column(name = "created_at", nullable = false)
    private final OffsetDateTime createdAt;
}
