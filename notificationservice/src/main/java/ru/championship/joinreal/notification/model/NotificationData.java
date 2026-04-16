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

    @Column(name = "event_id")
    private final Long eventId;

    @Column(name = "event_name")
    private final String eventName;

    @Column(name = "event_owner_id")
    private final Long eventOwnerId;

    @Column(name = "comment")
    private final String comment;
}
