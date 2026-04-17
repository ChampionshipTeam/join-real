package ru.championship.joinreal.event.mapper.kafka;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.championship.joinreal.event.dto.kafka.EventMessageDTO;
import ru.championship.joinreal.event.entity.Event;

import java.time.ZoneOffset;

@Mapper(componentModel = "spring", imports = ZoneOffset.class)
public interface EventMessageMapper {

    @Mapping(target = "eventName", expression = "java(event.getTitle())")
    @Mapping(target = "eventId", expression = "java(event.getId())")
    @Mapping(target = "createdAt", expression = "java(event.getCreatedAt().atOffset(ZoneOffset.UTC))")
    EventMessageDTO toDto(Event event, Long subscriberId);
}
