package ru.championship.joinreal.event.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.championship.joinreal.event.entity.Application;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByEventId(Long eventId);
    List<Application> findByApplicantIdAndIdLessThanOrderByIdDesc(Long applicantId, Long id, Pageable pageable);
    List<Application> findByApplicantIdOrderByIdDesc(Long applicantId, Pageable pageable);
    Optional<Application> findByEventIdAndApplicantId(Long eventId, Long applicantId);

}