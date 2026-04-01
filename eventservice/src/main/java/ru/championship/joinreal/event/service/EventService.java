package ru.championship.joinreal.event.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.championship.joinreal.common.exception.ServiceException;
import ru.championship.joinreal.event.config.ApplicationProducer;
import ru.championship.joinreal.event.config.EventProducer;
import ru.championship.joinreal.event.dto.*;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;
import ru.championship.joinreal.event.dto.kafka.EventMessageDTO;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.entity.Event;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;
import ru.championship.joinreal.event.entity.enums.EventStatus;
import ru.championship.joinreal.event.entity.enums.Visibility;
import ru.championship.joinreal.event.mapper.ApplicationMapper;
import ru.championship.joinreal.event.mapper.EventMapper;
import ru.championship.joinreal.event.mapper.kafka.ApplicationMessageMapper;
import ru.championship.joinreal.event.mapper.kafka.EventMessageMapper;
import ru.championship.joinreal.event.repository.ApplicationRepository;
import ru.championship.joinreal.event.repository.EventRepository;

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
    private final ApplicationProducer applicationProducer;
    private final EventProducer eventProducer;
    private final ApplicationMessageMapper applicationMessageMapper;
    private final EventMessageMapper eventMessageMapper;

    @Transactional
    public EventDTO createEvent(EventRequest req, Long ownerId) {
        if (req.getVisibility() == Visibility.DELETED) {
            throw new ServiceException("Cannot create event with DELETED visibility", HttpStatus.BAD_REQUEST);
        }

        Event event = eventMapper.toEntity(req, ownerId);
        Event saved = eventRepository.save(event);
        sendEventMessageToKafka(event);

        return eventMapper.toDTO(saved);
    }

    private void sendEventMessageToKafka(Event event) {
        String key = event.getStatus() + "_" + event.getId();
        EventMessageDTO eventMessage = eventMessageMapper.toDto(event);

        eventProducer.send(key, eventMessage);
    }

    public EventFeedResponse getFeed(Long start, Integer count) {
        int limit = (count == null || count < 1) ? 20 : Math.min(count, 100);

        Pageable pageable = PageRequest.of(0, limit);

        List<Event> events = (start == null)
                ? eventRepository.findAllByOrderByIdDesc(pageable)
                : eventRepository.findByIdLessThanOrderByIdDesc(start, pageable);

        // TODO: добавить фильтры по городу, дате, тегам и т.д.

        return new EventFeedResponse(events.stream()
                .map(eventMapper::toDTO)
                .collect(Collectors.toList()));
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

        // Проверка, что событие ещё не началось
        if (event.getEventDate().isBefore(java.time.LocalDate.now())) {
            throw new ServiceException("Cannot edit event that has already started", HttpStatus.BAD_REQUEST);
        }

        // Дополнительная проверка времени
        if (req.getStartTime() != null && req.getEndTimeApprox() != null &&
                !req.getEndTimeApprox().isAfter(req.getStartTime())) {
            throw new ServiceException("End time must be after start time", HttpStatus.BAD_REQUEST);
        }

        eventMapper.patchEntity(event, req);

        return eventMapper.toDTO(eventRepository.save(event));
    }

    @Transactional
    public ApplicationSubmitResponse submitApplication(Long eventId, Long applicantId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        if (event.getOwnerId().equals(applicantId)) {
            throw new ServiceException("Cannot apply to your own event", HttpStatus.BAD_REQUEST);
        }

        List<Application> existingApps = applicationRepository.findByEventId(eventId).stream()
                .filter(app -> app.getApplicantId().equals(applicantId))
                .toList();

        if (!existingApps.isEmpty()) {
            return new ApplicationSubmitResponse(existingApps.get(0).getId());
        }

        Application app = Application.builder()
                .eventId(eventId)
                .applicantId(applicantId)
                .status(ApplicationStatus.PENDING)
                .build();

        Application saved = applicationRepository.save(app);
        sendApplicationMessageToKafka(saved);

        return new ApplicationSubmitResponse(saved.getId());
    }

    private void sendApplicationMessageToKafka(Application application) {
        String key = application.getStatus() + "_" + application.getId();
        ApplicationMessageDTO applicationMessage = applicationMessageMapper.toDto(application, this);

        applicationProducer.send(key, applicationMessage);
    }

    public ApplicationListResponse getApplicationsByEvent(Long eventId, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        List<Application> applications;

        if (event.getOwnerId().equals(userId)) {
            applications = applicationRepository.findByEventId(eventId);
        } else {
            applications = applicationRepository.findByEventId(eventId).stream()
                    .filter(app -> app.getApplicantId().equals(userId))
                    .toList();
        }

        List<ApplicationDTO> dtos = applications.stream()
                .map(applicationMapper::toDTO)
                .collect(Collectors.toList());

        return new ApplicationListResponse(dtos);
    }

    public ApplicationDTO getApplication(Long id) {
        return applicationRepository.findById(id)
                .map(applicationMapper::toDTO)
                .orElseThrow(() -> new ServiceException("Application not found", HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void approveApplication(Long id, Long userId) {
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
        applicationRepository.save(app);
        sendApplicationMessageToKafka(app);

        // Автоматическое закрытие события при достижении лимита участников
        long approvedCount = applicationRepository.findByEventId(app.getEventId()).stream()
                .filter(a -> a.getStatus() == ApplicationStatus.APPROVED)
                .count();

        if (approvedCount >= event.getRequiredParticipants()) {
            event.setStatus(EventStatus.CLOSED);
            eventRepository.save(event);
            log.info("Event {} is now full with {} approved participants", event.getId(), approvedCount);
        }
    }

    @Transactional
    public void rejectApplication(Long id, Long userId) {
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
        applicationRepository.save(app);
        sendApplicationMessageToKafka(app);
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