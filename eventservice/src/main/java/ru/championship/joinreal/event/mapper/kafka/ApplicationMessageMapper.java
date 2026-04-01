package ru.championship.joinreal.event.mapper.kafka;

import org.mapstruct.*;
import ru.championship.joinreal.event.dto.EventDTO;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.service.EventService;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring", imports = ZoneOffset.class)
public interface ApplicationMessageMapper {

    @Mapping(source = "comment", target = "reason")
    @Mapping(source = "applicantId", target = "ownerId")
    @Mapping(target = "createdAt", expression = "java(application.getCreatedAt().atOffset(ZoneOffset.UTC))")
    @Mapping(target = "eventName", ignore = true)
    @Mapping(target = "eventId", ignore = true)
    @Mapping(target = "eventOwnerId", ignore = true)
    ApplicationMessageDTO toDto(Application application, @Context EventService eventService);

    @AfterMapping
    default void enrichWithEventData(Application application,
                                     @MappingTarget ApplicationMessageDTO dto,
                                     @Context EventService eventService) {
        EventDTO eventInfo = eventService.getEvent(application.getEventId());
        dto.setEventId(eventInfo.getId());
        dto.setEventName(eventInfo.getTitle());
        dto.setEventOwnerId(eventInfo.getOwnerId());
    }
}
