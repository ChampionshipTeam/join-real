package ru.championship.joinreal.event.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.championship.joinreal.event.entity.Event;

import java.time.LocalDate;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    /**
     * Основной запрос для ленты с поддержкой всех фильтров.
     * Все параметры optional (если null — условие пропускается).
     */
    @Query("SELECT e FROM Event e " +
            "WHERE (:startId IS NULL OR e.id < :startId) " +
            "AND (:city IS NULL OR LOWER(e.city) = LOWER(:city)) " +
            "AND (:eventDateFrom IS NULL OR e.eventDate >= :eventDateFrom) " +
            "AND (:eventDateTo IS NULL OR e.eventDate <= :eventDateTo) " +
            "AND (:tags IS NULL OR EXISTS (SELECT t FROM e.tags t WHERE t IN :tags)) " +
            "ORDER BY e.id DESC")
    List<Event> findFilteredEvents(
            @Param("startId") Long startId,
            @Param("city") String city,
            @Param("eventDateFrom") LocalDate eventDateFrom,
            @Param("eventDateTo") LocalDate eventDateTo,
            @Param("tags") List<String> tags,
            Pageable pageable
    );
}