package ru.championship.joinreal.notification.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Entity
@Table(name = "notifications_data")
@NoArgsConstructor(force = true)
@RequiredArgsConstructor
@Getter
public class NotificationData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "event_id", nullable = false)
    private final long eventId;

    @Column(name = "event_name", nullable = false)
    private final String eventName;

    @Column(name = "reason", nullable = false)
    private final String reason;
}
