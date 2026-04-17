package ru.championship.joinreal.event.mapper.kafka;

import org.mapstruct.*;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.entity.Event;

import java.time.ZoneOffset;

@Mapper(componentModel = "spring", imports = ZoneOffset.class)
public interface ApplicationMessageMapper {
    @Mapping(source = "recipientId", target = "ownerId")
    @Mapping(target = "eventId", expression = "java(event.getId())")
    @Mapping(target = "eventName", expression = "java(event.getTitle())")
    @Mapping(target = "createdAt", expression = "java(application.getCreatedAt().atOffset(ZoneOffset.UTC))")
    ApplicationMessageDTO toDto(Application application, Event event, long recipientId, String comment);
}
