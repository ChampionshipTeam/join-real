package ru.championship.joinreal.event.mapper;

import org.springframework.stereotype.Component;
import ru.championship.joinreal.event.dto.EventDTO;
import ru.championship.joinreal.event.dto.EventRequest;
import ru.championship.joinreal.event.entity.Event;
import ru.championship.joinreal.event.entity.enums.EventStatus;
import ru.championship.joinreal.event.entity.enums.Visibility;

import java.util.ArrayList;

@Component
public class EventMapper {

    public Event toEntity(EventRequest req, Long ownerId) {
        if (req == null) return null;
        Event event = Event.builder()
                .title(req.getTitle())
                .city(req.getCity())
                .eventDate(req.getEventDate())
                .startTime(req.getStartTime())
                .endTimeApprox(req.getEndTimeApprox())
                .requiredParticipants(req.getRequiredParticipants())
                .ownerId(ownerId)
                .status(req.getStatus() != null ? req.getStatus() : EventStatus.OPEN)
                .visibility(req.getVisibility() != null ? req.getVisibility() : Visibility.PUBLIC)
                .build();
        if (req.getTags() != null) event.getTags().addAll(req.getTags());
        return event;
    }

    public EventDTO toDTO(Event event) {
        if (event == null) return null;
        return EventDTO.builder()
                .id(event.getId())
                .title(event.getTitle())
                .city(event.getCity())
                .eventDate(event.getEventDate())
                .startTime(event.getStartTime())
                .endTimeApprox(event.getEndTimeApprox())
                .requiredParticipants(event.getRequiredParticipants())
                .ownerId(event.getOwnerId())
                .status(event.getStatus())
                .visibility(event.getVisibility())
                .tags(new ArrayList<>(event.getTags()))
                .createdAt(event.getCreatedAt())
                .build();
    }

    public void patchEntity(Event event, EventRequest req) {
        if (req == null) return;
        if (req.getTitle() != null) event.setTitle(req.getTitle());
        if (req.getCity() != null) event.setCity(req.getCity());
        if (req.getEventDate() != null) event.setEventDate(req.getEventDate());
        if (req.getStartTime() != null) event.setStartTime(req.getStartTime());
        if (req.getEndTimeApprox() != null) event.setEndTimeApprox(req.getEndTimeApprox());
        if (req.getRequiredParticipants() != null) event.setRequiredParticipants(req.getRequiredParticipants());
        if (req.getStatus() != null) event.setStatus(req.getStatus());
        if (req.getVisibility() != null) event.setVisibility(req.getVisibility());
        if (req.getTags() != null) {
            event.getTags().clear();
            event.getTags().addAll(req.getTags());
        }
    }
}