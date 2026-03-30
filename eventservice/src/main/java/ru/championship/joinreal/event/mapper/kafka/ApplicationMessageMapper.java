package ru.championship.joinreal.event.mapper.kafka;

import org.mapstruct.*;
import ru.championship.joinreal.event.dto.EventDTO;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.service.EventService;

@Mapper(componentModel = "spring")
public interface ApplicationMessageMapper {

    @Mapping(target = "id", expression = "java(application.getStatus().name() + \"_\" + application.getId())")
    @Mapping(target = "status", expression = "java(application.getStatus().name())")
    @Mapping(source = "comment", target = "reason")
    @Mapping(source = "applicantId", target = "ownerId")
    @Mapping(target = "eventName", ignore = true)
    @Mapping(target = "eventOwnerId", ignore = true)
    ApplicationMessageDTO toDto(Application application, @Context EventService eventService);

    @AfterMapping
    default void enrichWithEventData(Application application,
                                     @MappingTarget ApplicationMessageDTO dto,
                                     @Context EventService eventService) {
        EventDTO eventInfo = eventService.getEvent(application.getEventId());
        dto.setEventName(eventInfo.getTitle());
        dto.setEventOwnerId(eventInfo.getOwnerId());
    }
}
