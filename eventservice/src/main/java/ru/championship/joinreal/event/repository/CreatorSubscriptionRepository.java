package ru.championship.joinreal.event.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.championship.joinreal.event.entity.CreatorSubscription;

import java.util.List;
import java.util.Optional;

public interface CreatorSubscriptionRepository extends JpaRepository<CreatorSubscription, Long> {

    Optional<CreatorSubscription> findBySubscriberIdAndCreatorId(Long subscriberId, Long creatorId);
    boolean existsBySubscriberIdAndCreatorId(Long subscriberId, Long creatorId);
    void deleteBySubscriberIdAndCreatorId(Long subscriberId, Long creatorId);

    List<CreatorSubscription> findBySubscriberIdOrderByIdDesc(Long subscriberId, Pageable pageable);
    List<CreatorSubscription> findBySubscriberIdAndIdLessThanOrderByIdDesc(Long subscriberId, Long id, Pageable pageable);

    List<CreatorSubscription> findByCreatorIdOrderByIdDesc(Long creatorId, Pageable pageable);
    List<CreatorSubscription> findByCreatorIdAndIdLessThanOrderByIdDesc(Long creatorId, Long id, Pageable pageable);
}