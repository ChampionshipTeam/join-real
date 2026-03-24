package ru.championship.joinreal.event.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.championship.joinreal.event.entity.Event;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByIdLessThanOrderByIdDesc(Long id, Pageable pageable);
    List<Event> findAllByOrderByIdDesc(Pageable pageable);
}