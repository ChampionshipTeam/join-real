package ru.championship.joinreal.event.mapper.kafka;

import org.mapstruct.*;
import ru.championship.joinreal.event.dto.kafka.ApplicationMessageDTO;
import ru.championship.joinreal.event.entity.Application;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring", imports = ZoneOffset.class)
public interface ApplicationMessageMapper {

    @Mapping(target = "reason", expression = "java(application.getComment())")
    @Mapping(target = "createdAt", expression = "java(application.getCreatedAt().atOffset(ZoneOffset.UTC))")
    ApplicationMessageDTO toDto(Application application, long eventId, String eventName, long ownerId);
}
