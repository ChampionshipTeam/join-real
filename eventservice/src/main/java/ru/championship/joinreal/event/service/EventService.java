package ru.championship.joinreal.event.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.championship.joinreal.common.exception.ServiceException;
import ru.championship.joinreal.event.dto.*;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.entity.Event;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;
import ru.championship.joinreal.event.entity.enums.EventStatus;
import ru.championship.joinreal.event.entity.enums.Visibility;
import ru.championship.joinreal.event.mapper.ApplicationMapper;
import ru.championship.joinreal.event.mapper.EventMapper;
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

    @Transactional
    public EventDTO createEvent(EventRequest req, Long ownerId) {
        if (req.getVisibility() == Visibility.DELETED) {
            throw new ServiceException("Cannot create event with DELETED visibility", HttpStatus.BAD_REQUEST);
        }

        Event event = eventMapper.toEntity(req, ownerId);
        Event saved = eventRepository.save(event);
        return eventMapper.toDTO(saved);
    }

    public EventFeedResponse getFeed(Long start, Integer count) {
        int limit = (count == null || count < 1) ? 20 : Math.min(count, 100); // мягкий лимит 100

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
                .orElseThrow(() -> new RuntimeException("Event not found"));
                //.orElseThrow(() -> new ServiceException("Event not found", HTTP_STATUS.NOT_FOUND));
    }

    @Transactional
    public EventDTO patchEvent(Long id, EventRequest req, Long userId) {
        Event event = eventRepository.findById(id)
                //.orElseThrow(() -> new RuntimeException("Event not found"));
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        if (!event.getOwnerId().equals(userId)) {
            throw new RuntimeException("Access denied: You are not the owner of this event");
            //throw new ServiceException("Access denied: You are not the owner of this event", HTTP_STATUS.FORBIDDEN);
        }

        // Проверка, что событие ещё не началось
        if (event.getEventDate().isBefore(java.time.LocalDate.now())) {
            throw new RuntimeException("Cannot edit event that has already started");
            //throw new ServiceException("Cannot edit event that has already started", HTTP_STATUS.BAD_REQUEST);
        }

        // Дополнительная проверка времени (если приходит в реквесте)
        if (req.getStartTime() != null && req.getEndTimeApprox() != null &&
                !req.getEndTimeApprox().isAfter(req.getStartTime())) {
            throw new RuntimeException("End time must be after start time");
        }

        eventMapper.patchEntity(event, req);
        return eventMapper.toDTO(eventRepository.save(event));
    }

    @Transactional
    public ApplicationSubmitResponse submitApplication(Long eventId, Long applicantId) {
        // Проверка существования события
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // Запрет подачи заявки на своё событие
        if (event.getOwnerId().equals(applicantId)) {
            throw new RuntimeException("Cannot apply to your own event");
        }

        // Проверка, не подана ли уже заявка
        List<Application> existingApps = applicationRepository.findByEventId(eventId).stream()
                .filter(app -> app.getApplicantId().equals(applicantId))
                .toList();

        if (!existingApps.isEmpty()) {
            // Возвращаем существующую заявку
            return new ApplicationSubmitResponse(existingApps.get(0).getId());
        }

        Application app = Application.builder()
                .eventId(eventId)
                .applicantId(applicantId)
                .status(ApplicationStatus.PENDING)
                .build();

        Application saved = applicationRepository.save(app);
        return new ApplicationSubmitResponse(saved.getId());
    }

    public ApplicationListResponse getApplicationsByEvent(Long eventId, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        List<Application> applications;

        if (event.getOwnerId().equals(userId)) {
            // Автор события видит все заявки
            applications = applicationRepository.findByEventId(eventId);
        } else {
            // Обычный пользователь видит только свою заявку (если есть)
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
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    // В approveApplication и rejectApplication — улучшаем логику переходов статусов
    @Transactional
    public void approveApplication(Long id, Long userId) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        Event event = eventRepository.findById(app.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (!event.getOwnerId().equals(userId)) {
            throw new RuntimeException("Access denied: You are not the owner of this event");
        }

        // Простое правило перехода статусов
        if (app.getStatus() == ApplicationStatus.REJECTED) {
            log.warn("Attempt to approve already REJECTED application with id: {}", id);
        }

        app.setStatus(ApplicationStatus.APPROVED);
        applicationRepository.save(app);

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
                .orElseThrow(() -> new RuntimeException("Application not found"));

        Event event = eventRepository.findById(app.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (!event.getOwnerId().equals(userId)) {
            throw new RuntimeException("Access denied: You are not the owner of this event");
        }

        if (app.getStatus() == ApplicationStatus.APPROVED) {
            log.warn("Attempt to reject already APPROVED application with id: {}", id);
        }

        app.setStatus(ApplicationStatus.REJECTED);
        applicationRepository.save(app);
    }

    public ApplicationListResponse getMyApplications(Long applicantId, Long start, Integer count) {
        if (count != null && count < 1) {
            throw new RuntimeException("Count must be greater than 0"); // жёсткая проверка по просьбе Никиты))
        }

        int limit = (count == null) ? 20 : Math.min(count, 100); // мягкий лимит

        Pageable pageable = PageRequest.of(0, limit);

        List<Application> list = (start == null)
                ? applicationRepository.findByApplicantIdOrderByIdDesc(applicantId, pageable)
                : applicationRepository.findByApplicantIdAndIdLessThanOrderByIdDesc(applicantId, start, pageable);

        return new ApplicationListResponse(list.stream()
                .map(applicationMapper::toDTO)
                .collect(Collectors.toList()));
    }
}