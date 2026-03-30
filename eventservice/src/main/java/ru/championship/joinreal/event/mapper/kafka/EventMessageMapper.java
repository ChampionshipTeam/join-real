package ru.championship.joinreal.event.mapper.kafka;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.championship.joinreal.event.dto.kafka.EventMessageDTO;
import ru.championship.joinreal.event.entity.Event;

@Mapper(componentModel = "spring")
public interface EventMessageMapper {
    @Mapping(target = "id", expression = "java(event.getStatus().name() + \"_\" + event.getId())")
    @Mapping(target = "status", expression = "java(event.getStatus().name())")
    @Mapping(source = "title", target = "eventName")
    EventMessageDTO toDto(Event event);
}
