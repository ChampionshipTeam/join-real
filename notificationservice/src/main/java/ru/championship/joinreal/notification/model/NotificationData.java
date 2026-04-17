package ru.championship.joinreal.notification.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notifications_data")
@NoArgsConstructor(force = true)
@AllArgsConstructor
@Getter
@Builder
public class NotificationData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id")
    private final Long eventId;

    @Column(name = "event_name")
    private final String eventName;

    @Column(name = "related_user_id")
    private final Long relatedUserId;

    @Column(name = "comment")
    private final String comment;
}
