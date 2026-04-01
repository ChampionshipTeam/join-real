package ru.championship.joinreal.event.mapper.kafka;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.championship.joinreal.event.dto.kafka.EventMessageDTO;
import ru.championship.joinreal.event.entity.Event;

@Mapper(componentModel = "spring")
public interface EventMessageMapper {

    @Mapping(source = "title", target = "eventName")
    @Mapping(source = "id", target = "eventId")
    EventMessageDTO toDto(Event event);
}
