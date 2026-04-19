package ru.championship.joinreal.event.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.championship.joinreal.event.entity.FavoriteEvent;
import ru.championship.joinreal.event.entity.FavoriteEventId;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public interface FavoriteEventRepository extends JpaRepository<FavoriteEvent, FavoriteEventId> {

    boolean existsById_UserIdAndId_EventId(Long userId, Long eventId);

    void deleteById_UserIdAndId_EventId(Long userId, Long eventId);

    @Query("SELECT f.id.eventId FROM FavoriteEvent f WHERE f.id.userId = :userId AND f.id.eventId IN :eventIds")
    Set<Long> findFavoriteEventIdsByUserAndEventIds(@Param("userId") Long userId,
                                                    @Param("eventIds") Iterable<Long> eventIds);

    @Query("SELECT f.id.eventId FROM FavoriteEvent f WHERE f.id.userId = :userId ORDER BY f.createdAt DESC")
    List<Long> findEventIdsByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT f.id.eventId FROM FavoriteEvent f WHERE f.id.userId = :userId AND f.createdAt < :cursor ORDER BY f.createdAt DESC")
    List<Long> findEventIdsByUserIdWithCursor(@Param("userId") Long userId,
                                              @Param("cursor") Instant cursor,
                                              Pageable pageable);
}