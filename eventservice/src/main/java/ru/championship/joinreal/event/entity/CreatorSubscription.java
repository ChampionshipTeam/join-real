package ru.championship.joinreal.event.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "creator_subscriptions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatorSubscription {

    @EmbeddedId
    private CreatorSubscriptionId id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public Long getSubscriberId() {
        return id.getSubscriberId();
    }

    public Long getCreatorId() {
        return id.getCreatorId();
    }
}