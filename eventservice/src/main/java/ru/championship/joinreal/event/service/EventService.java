package ru.championship.joinreal.event.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.championship.joinreal.common.exception.ServiceException;
import ru.championship.joinreal.event.dto.*;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.entity.Event;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;
import ru.championship.joinreal.event.entity.enums.Visibility;
import ru.championship.joinreal.event.mapper.ApplicationMapper;
import ru.championship.joinreal.event.mapper.EventMapper;
import ru.championship.joinreal.event.mapper.kafka.ApplicationMessageMapper;
import ru.championship.joinreal.event.repository.ApplicationRepository;
import ru.championship.joinreal.event.repository.EventRepository;
import ru.championship.joinreal.event.service.kafka.EventCreatedApplication;
import ru.championship.joinreal.event.service.kafka.EventCreatedEvent;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    private final EventRepository eventRepository;
    private final ApplicationRepository applicationRepository;
    private final EventMapper eventMapper;
    private final ApplicationMapper applicationMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final ApplicationMessageMapper applicationMessageMapper;

    @Transactional
    public EventDTO createEvent(EventRequest req, Long ownerId) {
        if (req.getVisibility() == Visibility.DELETED) {
            throw new ServiceException("Cannot create event with DELETED visibility", HttpStatus.BAD_REQUEST);
        }

        Event event = eventMapper.toEntity(req, ownerId);
        Event saved = eventRepository.save(event);

        //Пока отправляем создателю позже будет исправлено на отправку подписчикам
        eventPublisher.publishEvent(new EventCreatedEvent(saved));

        return eventMapper.toDTO(saved);
    }

    public EventFeedResponse getFeed(Long start, Integer count,
                                     String city,
                                     LocalDate eventDateFrom,
                                     LocalDate eventDateTo,
                                     String tagsStr,
                                     Long ownerId) {

        int limit = (count == null || count < 1) ? 20 : Math.min(count, 100);

        Pageable pageable = PageRequest.of(0, limit);

        String filterCity = (city != null && !city.trim().isEmpty()) ? city.trim() : null;
        List<String> filterTags = parseTags(tagsStr);

        List<Event> events = eventRepository.findFilteredEvents(
                start,
                filterCity,
                eventDateFrom,
                eventDateTo,
                filterTags,
                ownerId,
                pageable
        );

        return new EventFeedResponse(events.stream()
                .map(eventMapper::toDTO)
                .collect(Collectors.toList()));
    }

    private List<String> parseTags(String tagsStr) {
        if (tagsStr == null || tagsStr.trim().isEmpty()) {
            return null;
        }
        return Arrays.stream(tagsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public EventDTO getEvent(Long id) {
        return eventRepository.findById(id)
                .map(eventMapper::toDTO)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));
    }

    @Transactional
    public EventDTO patchEvent(Long id, EventRequest req, Long userId) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        if (!event.getOwnerId().equals(userId)) {
            throw new ServiceException("Access denied: You are not the owner of this event", HttpStatus.FORBIDDEN);
        }

        LocalDate effectiveDate = (req.getEventDate() != null) ? req.getEventDate() : event.getEventDate();
        LocalTime effectiveStartTime = (req.getStartTime() != null) ? req.getStartTime() : event.getStartTime();
        LocalTime effectiveEndTime = (req.getEndTimeApprox() != null) ? req.getEndTimeApprox() : event.getEndTimeApprox();

        java.time.LocalDateTime eventStartDateTime = java.time.LocalDateTime.of(effectiveDate, effectiveStartTime);
        if (eventStartDateTime.isBefore(java.time.LocalDateTime.now())) {
            throw new ServiceException("Event start time cannot be in the past", HttpStatus.BAD_REQUEST);
        }

        if (effectiveEndTime != null && !effectiveEndTime.isAfter(effectiveStartTime)) {
            throw new ServiceException("End time must be after start time", HttpStatus.BAD_REQUEST);
        }

        eventMapper.patchEntity(event, req);
        Event savedEvent = eventRepository.save(event);

        log.info("Event {} updated by user {}", id, userId);
        return eventMapper.toDTO(savedEvent);
    }

    @Transactional
    public ApplicationSubmitResponse submitApplication(Long eventId, Long applicantId, String applicantComment) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        if (event.getOwnerId().equals(applicantId)) {
            throw new ServiceException("Cannot apply to your own event", HttpStatus.BAD_REQUEST);
        }

        applicationRepository.findByEventIdAndApplicantId(eventId, applicantId)
                .ifPresent(existing -> {
                    throw new ServiceException("You have already applied to this event", HttpStatus.BAD_REQUEST);
                });

        Application app = Application.builder()
                .eventId(eventId)
                .applicantId(applicantId)
                .status(ApplicationStatus.PENDING)
                .applicantComment(applicantComment)
                .build();

        Application saved = applicationRepository.save(app);
        sendApplicationToKafka(saved, event);

        return new ApplicationSubmitResponse(saved.getId());
    }

    private void sendApplicationToKafka(Application application, Event event) {
        long ownerId;
        String comment;

        if (application.getStatus() == ApplicationStatus.PENDING) {
            ownerId = event.getOwnerId();
            comment = application.getApplicantComment();
        } else {
            ownerId = application.getApplicantId();
            comment = application.getOrganizerComment();
        }

        ApplicationMessageDTO applicationMessage = applicationMessageMapper.toDto(application, event, ownerId, comment);
        eventPublisher.publishEvent(new EventCreatedApplication(application.getId(), application.getStatus(),
                applicationMessage));
    }

    public ApplicationListResponse getApplicationsByEvent(Long eventId, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        List<ApplicationDTO> dtos;

        if (event.getOwnerId().equals(userId)) {
            List<Application> applications = applicationRepository.findByEventId(eventId);
            dtos = applications.stream()
                    .map(applicationMapper::toDTO)
                    .collect(Collectors.toList());
        } else {
            Application app = applicationRepository
                    .findByEventIdAndApplicantId(eventId, userId)
                    .orElseThrow(() -> new ServiceException("Application not found", HttpStatus.NOT_FOUND));

            dtos = List.of(applicationMapper.toDTO(app));
        }

        return new ApplicationListResponse(dtos);
    }

    public ApplicationDTO getApplication(Long id, Long userId) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Application not found", HttpStatus.NOT_FOUND));

        Event event = eventRepository.findById(app.getEventId())
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        if (!app.getApplicantId().equals(userId) && !event.getOwnerId().equals(userId)) {
            throw new ServiceException("Access denied: You cannot view this application", HttpStatus.FORBIDDEN);
        }

        return applicationMapper.toDTO(app);
    }

    @Transactional
    public void approveApplication(Long id, Long userId, String organizerComment) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Application not found", HttpStatus.NOT_FOUND));

        Event event = eventRepository.findById(app.getEventId())
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        if (!event.getOwnerId().equals(userId)) {
            throw new ServiceException("Access denied: You are not the owner of this event", HttpStatus.FORBIDDEN);
        }

        if (app.getStatus() == ApplicationStatus.REJECTED) {
            log.warn("Attempt to approve already REJECTED application with id: {}", id);
        }

        app.setStatus(ApplicationStatus.APPROVED);
        app.setOrganizerComment(organizerComment);
        Application saved = applicationRepository.save(app);
        sendApplicationToKafka(saved, event);
    }

    @Transactional
    public void rejectApplication(Long id, Long userId, String organizerComment) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Application not found", HttpStatus.NOT_FOUND));

        Event event = eventRepository.findById(app.getEventId())
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        if (!event.getOwnerId().equals(userId)) {
            throw new ServiceException("Access denied: You are not the owner of this event", HttpStatus.FORBIDDEN);
        }

        if (app.getStatus() == ApplicationStatus.APPROVED) {
            log.warn("Attempt to reject already APPROVED application with id: {}", id);
        }

        app.setStatus(ApplicationStatus.REJECTED);
        app.setOrganizerComment(organizerComment);
        Application saved = applicationRepository.save(app);
        sendApplicationToKafka(saved, event);
    }

    public ApplicationListResponse getMyApplications(Long applicantId, Long start, Integer count) {
        if (count != null && count < 1) {
            throw new ServiceException("Count must be greater than 0", HttpStatus.BAD_REQUEST);
        }

        int limit = (count == null) ? 20 : Math.min(count, 100);

        Pageable pageable = PageRequest.of(0, limit);

        List<Application> list = (start == null)
                ? applicationRepository.findByApplicantIdOrderByIdDesc(applicantId, pageable)
                : applicationRepository.findByApplicantIdAndIdLessThanOrderByIdDesc(applicantId, start, pageable);

        return new ApplicationListResponse(list.stream()
                .map(applicationMapper::toDTO)
                .collect(Collectors.toList()));
    }
}