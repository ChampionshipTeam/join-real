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
import ru.championship.joinreal.event.dto.application.ApplicationDTO;
import ru.championship.joinreal.event.dto.application.ApplicationListResponse;
import ru.championship.joinreal.event.dto.application.ApplicationSubmitResponse;
import ru.championship.joinreal.event.dto.creatorsub.*;
import ru.championship.joinreal.event.dto.event.EventDTO;
import ru.championship.joinreal.event.dto.event.EventFeedResponse;
import ru.championship.joinreal.event.dto.event.EventRequest;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;
import ru.championship.joinreal.event.entity.*;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;
import ru.championship.joinreal.event.entity.enums.Visibility;
import ru.championship.joinreal.event.mapper.ApplicationMapper;
import ru.championship.joinreal.event.mapper.CreatorSubscriptionMapper;
import ru.championship.joinreal.event.mapper.EventMapper;
import ru.championship.joinreal.event.mapper.kafka.ApplicationMessageMapper;
import ru.championship.joinreal.event.repository.ApplicationRepository;
import ru.championship.joinreal.event.repository.CreatorSubscriptionRepository;
import ru.championship.joinreal.event.repository.EventRepository;
import ru.championship.joinreal.event.repository.FavoriteEventRepository;
import ru.championship.joinreal.event.service.kafka.EventCreatedApplication;
import ru.championship.joinreal.event.service.kafka.EventCreatedEvent;
import ru.championship.joinreal.event.service.kafka.EventCreatedSubscription;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    private final EventRepository eventRepository;
    private final ApplicationRepository applicationRepository;
    private final CreatorSubscriptionRepository creatorSubscriptionRepository;
    private final FavoriteEventRepository favoriteEventRepository;

    private final EventMapper eventMapper;
    private final ApplicationMapper applicationMapper;
    private final CreatorSubscriptionMapper creatorSubscriptionMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final ApplicationMessageMapper applicationMessageMapper;

    @Transactional
    public EventDTO createEvent(EventRequest req, Long ownerId) {
        if (req.getVisibility() == Visibility.DELETED) {
            throw new ServiceException("Cannot create event with DELETED visibility", HttpStatus.BAD_REQUEST);
        }

        log.info("User {} is creating a new event with title: {}", ownerId, req.getTitle());

        Event event = eventMapper.toEntity(req, ownerId);
        Event saved = eventRepository.save(event);

        log.info("Event {} successfully created by user {}", saved.getId(), ownerId);

        // Отправляем уведомления всем подписчикам организатора
        List<CreatorSubscription> subscriptions = creatorSubscriptionRepository
                .findById_CreatorIdOrderByCreatedAtDesc(ownerId, Pageable.unpaged());
        for (CreatorSubscription subscription : subscriptions) {
            eventPublisher.publishEvent(new EventCreatedEvent(saved, subscription.getSubscriberId()));
        }

        return eventMapper.toDTO(saved);
    }

    public EventFeedResponse getFeed(Long start,
                                     Integer count,
                                     String city,
                                     LocalDate eventDateFrom,
                                     LocalDate eventDateTo,
                                     String tagsStr,
                                     Long currentUserId,
                                     Long ownerId) {

        int limit = (count == null || count < 1) ? 20 : Math.min(count, 100);
        Pageable pageable = PageRequest.of(0, limit);

        String filterCity = (city != null && !city.trim().isEmpty()) ? city.trim() : null;
        List<String> filterTags = parseTags(tagsStr);

        log.info("Fetching event feed for user {}: city={}, dates=[{} - {}], tags={}, start={}, count={}",
                currentUserId, filterCity, eventDateFrom, eventDateTo, filterTags, start, limit);

        List<Event> events = eventRepository.findFilteredEvents(
                start,
                filterCity,
                eventDateFrom,
                eventDateTo,
                filterTags,
                ownerId,
                pageable
        );

        final Set<Long> subscribedCreatorIds;
        final Set<Long> favoritedEventIds;

        if (currentUserId != null && !events.isEmpty()) {
            Set<Long> ownerIds = events.stream()
                    .map(Event::getOwnerId)
                    .collect(Collectors.toSet());
            subscribedCreatorIds = eventRepository.findSubscribedCreatorIds(currentUserId, ownerIds);

            Set<Long> eventIds = events.stream()
                    .map(Event::getId)
                    .collect(Collectors.toSet());
            favoritedEventIds = favoriteEventRepository.findFavoriteEventIdsByUserAndEventIds(currentUserId, eventIds);
        } else {
            subscribedCreatorIds = Set.of();
            favoritedEventIds = Set.of();
        }

        List<EventDTO> dtos = events.stream()
                .map(event -> {
                    EventDTO dto = eventMapper.toDTO(event);
                    dto.setSubscribedToOwner(subscribedCreatorIds.contains(event.getOwnerId()));
                    dto.setFavourite(favoritedEventIds.contains(event.getId()));
                    return dto;
                })
                .collect(Collectors.toList());

        log.info("Returned {} events in feed", dtos.size());
        return new EventFeedResponse(dtos);
    }

    public EventDTO getEvent(Long id, Long currentUserId) {
        log.info("User {} is fetching event {}", currentUserId, id);

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        EventDTO dto = eventMapper.toDTO(event);

        if (currentUserId != null) {
            boolean isSubscribed = creatorSubscriptionRepository
                    .existsById_SubscriberIdAndId_CreatorId(currentUserId, event.getOwnerId());
            dto.setSubscribedToOwner(isSubscribed);

            boolean isFavourite = favoriteEventRepository
                    .existsById_UserIdAndId_EventId(currentUserId, id);
            dto.setFavourite(isFavourite);
        } else {
            dto.setSubscribedToOwner(false);
            dto.setFavourite(false);
        }

        return dto;
    }

    @Transactional
    public EventDTO patchEvent(Long id, EventRequest req, Long userId) {
        log.info("User {} is attempting to update event {}", userId, id);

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

        log.info("Event {} successfully updated by user {}", id, userId);
        return eventMapper.toDTO(savedEvent);
    }

    @Transactional
    public ApplicationSubmitResponse submitApplication(Long eventId, Long applicantId, String applicantComment) {
        log.info("User {} is submitting application to event {}", applicantId, eventId);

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

        log.info("Application {} successfully created for event {} by user {}", saved.getId(), eventId, applicantId);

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
        log.info("User {} is fetching applications for event {}", userId, eventId);

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        List<ApplicationDTO> dtos;

        if (event.getOwnerId().equals(userId)) {
            List<Application> applications = applicationRepository.findByEventId(eventId);
            dtos = applications.stream()
                    .map(applicationMapper::toDTO)
                    .collect(Collectors.toList());
            log.info("Returned {} applications for event {} (as owner)", dtos.size(), eventId);
        } else {
            Application app = applicationRepository
                    .findByEventIdAndApplicantId(eventId, userId)
                    .orElseThrow(() -> new ServiceException("Application not found", HttpStatus.NOT_FOUND));

            dtos = List.of(applicationMapper.toDTO(app));
            log.info("Returned 1 application for event {} (as applicant)", eventId);
        }

        return new ApplicationListResponse(dtos);
    }

    public ApplicationDTO getApplication(Long id, Long userId) {
        log.info("User {} is fetching application {}", userId, id);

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
        log.info("User {} is approving application {}", userId, id);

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
        log.info("Application {} successfully approved by user {}", id, userId);
        sendApplicationToKafka(saved, event);
    }

    @Transactional
    public void rejectApplication(Long id, Long userId, String organizerComment) {
        log.info("User {} is rejecting application {}", userId, id);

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
        log.info("Application {} successfully rejected by user {}", id, userId);
        sendApplicationToKafka(saved, event);
    }

    public ApplicationListResponse getMyApplications(Long applicantId, Long start, Integer count) {
        if (count != null && count < 1) {
            throw new ServiceException("Count must be greater than 0", HttpStatus.BAD_REQUEST);
        }

        int limit = (count == null) ? 20 : Math.min(count, 100);
        Pageable pageable = PageRequest.of(0, limit);

        log.info("User {} is fetching their applications (start={}, count={})", applicantId, start, limit);

        List<Application> list = (start == null)
                ? applicationRepository.findByApplicantIdOrderByIdDesc(applicantId, pageable)
                : applicationRepository.findByApplicantIdAndIdLessThanOrderByIdDesc(applicantId, start, pageable);

        List<ApplicationDTO> dtos = list.stream()
                .map(applicationMapper::toDTO)
                .collect(Collectors.toList());

        log.info("Returned {} applications for user {}", dtos.size(), applicantId);

        return new ApplicationListResponse(dtos);
    }

    @Transactional
    public void subscribeToCreator(Long subscriberId, Long creatorId) {
        if (subscriberId.equals(creatorId)) {
            throw new ServiceException("Cannot subscribe to yourself", HttpStatus.BAD_REQUEST);
        }

        if (creatorSubscriptionRepository.existsById_SubscriberIdAndId_CreatorId(subscriberId, creatorId)) {
            throw new ServiceException("Already subscribed to this creator", HttpStatus.CONFLICT);
        }

        log.info("User {} is subscribing to creator {}", subscriberId, creatorId);

        CreatorSubscription subscription = CreatorSubscription.builder()
                .id(new CreatorSubscriptionId(subscriberId, creatorId))
                .build();

        CreatorSubscription saved = creatorSubscriptionRepository.save(subscription);

        log.info("User {} successfully subscribed to creator {}", subscriberId, creatorId);

        eventPublisher.publishEvent(new EventCreatedSubscription(saved));
    }

    @Transactional
    public void unsubscribeFromCreator(Long subscriberId, Long creatorId) {
        if (!creatorSubscriptionRepository.existsById_SubscriberIdAndId_CreatorId(subscriberId, creatorId)) {
            throw new ServiceException("Subscription not found", HttpStatus.NOT_FOUND);
        }

        log.info("User {} is unsubscribing from creator {}", subscriberId, creatorId);

        creatorSubscriptionRepository.deleteById_SubscriberIdAndId_CreatorId(subscriberId, creatorId);

        log.info("User {} successfully unsubscribed from creator {}", subscriberId, creatorId);
    }

    public boolean isSubscribedToCreator(Long subscriberId, Long creatorId) {
        boolean isSubscribed = creatorSubscriptionRepository
                .existsById_SubscriberIdAndId_CreatorId(subscriberId, creatorId);
        log.debug("Subscription check: user {} → creator {} = {}", subscriberId, creatorId, isSubscribed);
        return isSubscribed;
    }

    public CreatorSubscriptionListResponse getMyCreatorSubscriptions(Long subscriberId, Long start, Integer count) {
        if (count != null && count < 1) {
            throw new ServiceException("Count must be greater than 0", HttpStatus.BAD_REQUEST);
        }

        int limit = (count == null) ? 20 : Math.min(count, 100);
        Pageable pageable = PageRequest.of(0, limit);

        log.info("User {} is fetching their creator subscriptions (start={}, count={})", subscriberId, start, limit);

        List<CreatorSubscription> list = (start == null)
                ? creatorSubscriptionRepository.findById_SubscriberIdOrderByCreatedAtDesc(subscriberId, pageable)
                : creatorSubscriptionRepository.findById_SubscriberIdAndCreatedAtLessThanOrderByCreatedAtDesc(
                subscriberId, getCreatedAtCursor(start), pageable);

        List<MyCreatorSubscriptionInfoDTO> dtos = list.stream()
                .map(creatorSubscriptionMapper::toMySubscriptionDTO)
                .toList();

        log.info("Returned {} creator subscriptions for user {}", dtos.size(), subscriberId);

        return new CreatorSubscriptionListResponse(dtos);
    }

    public SubscriberListResponse getSubscribersForCreator(Long creatorId, Long start, Integer count) {
        if (count != null && count < 1) {
            throw new ServiceException("Count must be greater than 0", HttpStatus.BAD_REQUEST);
        }

        int limit = (count == null) ? 20 : Math.min(count, 100);
        Pageable pageable = PageRequest.of(0, limit);

        log.info("User {} is fetching their subscribers (start={}, count={})", creatorId, start, limit);

        List<CreatorSubscription> list = (start == null)
                ? creatorSubscriptionRepository.findById_CreatorIdOrderByCreatedAtDesc(creatorId, pageable)
                : creatorSubscriptionRepository.findById_CreatorIdAndCreatedAtLessThanOrderByCreatedAtDesc(
                creatorId, getCreatedAtCursor(start), pageable);

        List<SubscriberInfoDTO> dtos = list.stream()
                .map(creatorSubscriptionMapper::toSubscriberDTO)
                .toList();

        log.info("Returned {} subscribers for user {}", dtos.size(), creatorId);

        return new SubscriberListResponse(dtos);
    }

    @Transactional
    public void addToFavorites(Long userId, Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ServiceException("Event not found", HttpStatus.NOT_FOUND));

        if (event.getVisibility() == Visibility.DELETED) {
            throw new ServiceException("Cannot add deleted event to favorites", HttpStatus.BAD_REQUEST);
        }

        if (event.getOwnerId().equals(userId)) {
            throw new ServiceException("Cannot add your own event to favorites", HttpStatus.BAD_REQUEST);
        }

        if (favoriteEventRepository.existsById_UserIdAndId_EventId(userId, eventId)) {
            throw new ServiceException("Event already in favorites", HttpStatus.CONFLICT);
        }

        FavoriteEvent favorite = FavoriteEvent.builder()
                .id(new FavoriteEventId(userId, eventId))
                .build();

        favoriteEventRepository.save(favorite);
        log.info("User {} added event {} to favorites", userId, eventId);
    }

    @Transactional
    public void removeFromFavorites(Long userId, Long eventId) {
        if (!favoriteEventRepository.existsById_UserIdAndId_EventId(userId, eventId)) {
            throw new ServiceException("Favorite not found", HttpStatus.NOT_FOUND);
        }

        favoriteEventRepository.deleteById_UserIdAndId_EventId(userId, eventId);
        log.info("User {} removed event {} from favorites", userId, eventId);
    }

    public EventFeedResponse getFavoriteEvents(Long userId, Long start, Integer count) {
        int limit = (count == null) ? 20 : Math.min(count, 100);
        Pageable pageable = PageRequest.of(0, limit);

        List<Long> eventIds;
        if (start == null) {
            eventIds = favoriteEventRepository.findEventIdsByUserId(userId, pageable);
        } else {
            Instant cursor = Instant.ofEpochMilli(start);
            eventIds = favoriteEventRepository.findEventIdsByUserIdWithCursor(userId, cursor, pageable);
        }

        if (eventIds.isEmpty()) {
            return new EventFeedResponse(List.of());
        }

        List<Event> events = eventRepository.findAllById(eventIds).stream()
                .filter(event -> event.getVisibility() != Visibility.DELETED)
                .toList();

        Map<Long, Event> eventMap = events.stream()
                .collect(Collectors.toMap(Event::getId, e -> e));

        List<Event> orderedEvents = eventIds.stream()
                .map(eventMap::get)
                .filter(Objects::nonNull)
                .toList();

        Set<Long> subscribedCreatorIds;
        if (!orderedEvents.isEmpty()) {
            Set<Long> ownerIds = orderedEvents.stream()
                    .map(Event::getOwnerId)
                    .collect(Collectors.toSet());
            subscribedCreatorIds = eventRepository.findSubscribedCreatorIds(userId, ownerIds);
        } else {
            subscribedCreatorIds = Set.of();
        }

        List<EventDTO> dtos = orderedEvents.stream()
                .map(event -> {
                    EventDTO dto = eventMapper.toDTO(event);
                    dto.setSubscribedToOwner(subscribedCreatorIds.contains(event.getOwnerId()));
                    dto.setFavourite(true);
                    return dto;
                })
                .toList();

        return new EventFeedResponse(dtos);
    }

    private List<String> parseTags(String tagsStr) {
        if (tagsStr == null || tagsStr.trim().isEmpty()) {
            return null;
        }
        return Arrays.stream(tagsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toList());
    }

    private Instant getCreatedAtCursor(Long start) {
        return start == null ? null : Instant.ofEpochMilli(start);
    }
}