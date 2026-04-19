package ru.championship.joinreal.event.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "favorite_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteEvent {

    @EmbeddedId
    private FavoriteEventId id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public Long getUserId() {
        return id.getUserId();
    }

    public Long getEventId() {
        return id.getEventId();
    }
}