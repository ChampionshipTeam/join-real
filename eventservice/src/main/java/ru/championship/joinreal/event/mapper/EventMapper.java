package ru.championship.joinreal.event.mapper;

import org.mapstruct.*;
import ru.championship.joinreal.event.dto.event.EventDTO;
import ru.championship.joinreal.event.dto.event.EventRequest;
import ru.championship.joinreal.event.entity.Event;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface EventMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", source = "ownerId")
    @Mapping(target = "status", constant = "OPEN")
    @Mapping(target = "visibility",
            expression = "java(req != null && req.getVisibility() != null ? " +
                    "req.getVisibility() : ru.championship.joinreal.event.entity.enums.Visibility.PUBLIC)")
    Event toEntity(EventRequest req, Long ownerId);

    @Mapping(target = "subscribedToOwner", ignore = true)
    @Mapping(target = "syncStatus", constant = "PENDING")
    EventDTO toDTO(Event event);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void patchEntity(@MappingTarget Event event, EventRequest req);

    default Set<String> map(List<String> tags) {
        return tags == null ? new HashSet<>() : new HashSet<>(tags);
    }

    default List<String> map(Set<String> tags) {
        return tags == null ? null : List.copyOf(tags);
    }
}