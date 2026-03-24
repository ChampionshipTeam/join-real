package ru.championship.joinreal.event.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.championship.joinreal.event.dto.*;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.entity.Event;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;
import ru.championship.joinreal.event.mapper.ApplicationMapper;
import ru.championship.joinreal.event.mapper.EventMapper;
import ru.championship.joinreal.event.repository.ApplicationRepository;
import ru.championship.joinreal.event.repository.EventRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    private final EventRepository eventRepository;
    private final ApplicationRepository applicationRepository;
    private final EventMapper eventMapper;
    private final ApplicationMapper applicationMapper;

    @Transactional
    public EventDTO createEvent(EventRequest req, Long ownerId) {
        Event event = eventMapper.toEntity(req, ownerId);
        Event saved = eventRepository.save(event);
        return eventMapper.toDTO(saved);
    }

    public EventFeedResponse getFeed(Long start, Integer count) {
        int limit = (count == null || count < 1) ? 20 : count;
        Pageable pageable = PageRequest.of(0, limit);

        List<Event> events = (start == null)
                ? eventRepository.findAllByOrderByIdDesc(pageable)
                : eventRepository.findByIdLessThanOrderByIdDesc(start, pageable);

        return new EventFeedResponse(events.stream()
                .map(eventMapper::toDTO)
                .collect(Collectors.toList()));
    }

    public EventDTO getEvent(Long id) {
        return eventRepository.findById(id)
                .map(eventMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
    }

    @Transactional
    public EventDTO patchEvent(Long id, EventRequest req, Long userId) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (!event.getOwnerId().equals(userId)) {
            throw new RuntimeException("Access denied: You are not the owner of this event");
        }

        eventMapper.patchEntity(event, req);
        return eventMapper.toDTO(eventRepository.save(event));
    }

    @Transactional
    public ApplicationSubmitResponse submitApplication(Long eventId, Long applicantId) {
        Application app = Application.builder()
                .eventId(eventId)
                .applicantId(applicantId)
                .status(ApplicationStatus.PENDING)
                .build();
        Application saved = applicationRepository.save(app);
        return new ApplicationSubmitResponse(saved.getId());
    }

    public ApplicationListResponse getApplicationsByEvent(Long eventId) {
        List<ApplicationDTO> list = applicationRepository.findByEventId(eventId).stream()
                .map(applicationMapper::toDTO)
                .collect(Collectors.toList());
        return new ApplicationListResponse(list);
    }

    public ApplicationDTO getApplication(Long id) {
        return applicationRepository.findById(id)
                .map(applicationMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    @Transactional
    public void approveApplication(Long id) {
        applicationRepository.findById(id).ifPresent(app -> {
            app.setStatus(ApplicationStatus.APPROVED);
            applicationRepository.save(app);
        });
    }

    @Transactional
    public void rejectApplication(Long id) {
        applicationRepository.findById(id).ifPresent(app -> {
            app.setStatus(ApplicationStatus.REJECTED);
            applicationRepository.save(app);
        });
    }

    public ApplicationListResponse getMyApplications(Long applicantId, Long start, Integer count) {
        int limit = (count == null || count < 1) ? 20 : count;
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, limit);

        List<Application> list = (start == null)
                ? applicationRepository.findByApplicantIdOrderByIdDesc(applicantId, pageable)
                : applicationRepository.findByApplicantIdAndIdLessThanOrderByIdDesc(applicantId, start, pageable);

        return new ApplicationListResponse(list.stream()
                .map(applicationMapper::toDTO)
                .collect(Collectors.toList()));
    }
}