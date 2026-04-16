package ru.championship.joinreal.event.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.championship.joinreal.event.entity.CreatorSubscription;
import ru.championship.joinreal.event.entity.CreatorSubscriptionId;

import java.time.Instant;
import java.util.List;

public interface CreatorSubscriptionRepository
        extends JpaRepository<CreatorSubscription, CreatorSubscriptionId> {

    boolean existsById_SubscriberIdAndId_CreatorId(Long subscriberId, Long creatorId);

    void deleteById_SubscriberIdAndId_CreatorId(Long subscriberId, Long creatorId);

    // Мои подписки (пагинация по createdAt DESC)
    List<CreatorSubscription> findById_SubscriberIdOrderByCreatedAtDesc(
            Long subscriberId, Pageable pageable);

    List<CreatorSubscription> findById_SubscriberIdAndCreatedAtLessThanOrderByCreatedAtDesc(
            Long subscriberId, Instant createdAtCursor, Pageable pageable);


    // Мои подписчики (пагинация по createdAt DESC)
    List<CreatorSubscription> findById_CreatorIdOrderByCreatedAtDesc(
            Long creatorId, Pageable pageable);

    List<CreatorSubscription> findById_CreatorIdAndCreatedAtLessThanOrderByCreatedAtDesc(
            Long creatorId, Instant createdAtCursor, Pageable pageable);

    List<CreatorSubscription> findById_CreatorIdOrderByCreatedAtDesc(
            Long creatorId);
}