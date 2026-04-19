package ru.championship.joinreal.event.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.championship.joinreal.event.entity.Event;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("SELECT e FROM Event e " +
            "WHERE (:startId IS NULL OR e.id < :startId) " +
            "AND (:city IS NULL OR LOWER(e.city) = LOWER(CAST(:city AS string))) " +
            "AND (:eventDateFrom IS NULL OR e.eventDate >= :eventDateFrom) " +
            "AND (:eventDateTo IS NULL OR e.eventDate <= :eventDateTo) " +
            "AND (:ownerId IS NULL OR e.ownerId = :ownerId) " +
            "AND (:tags IS NULL OR EXISTS (SELECT t FROM e.tags t WHERE LOWER(t) IN (:tags))) " +
            "ORDER BY e.id DESC")
    List<Event> findFilteredEvents(
            @Param("startId") Long startId,
            @Param("city") String city,
            @Param("eventDateFrom") LocalDate eventDateFrom,
            @Param("eventDateTo") LocalDate eventDateTo,
            @Param("tags") List<String> tags,
            @Param("ownerId") Long ownerId,
            Pageable pageable
    );

    @Query("""
    SELECT cs.id.creatorId\s
    FROM CreatorSubscription cs\s
    WHERE cs.id.subscriberId = :subscriberId\s
      AND cs.id.creatorId IN :creatorIds
   \s""")
    Set<Long> findSubscribedCreatorIds(
            @Param("subscriberId") Long subscriberId,
            @Param("creatorIds") Collection<Long> creatorIds
    );
}