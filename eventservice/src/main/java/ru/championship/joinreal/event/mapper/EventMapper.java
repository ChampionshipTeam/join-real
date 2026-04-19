package ru.championship.joinreal.event.mapper;

import org.mapstruct.*;
import ru.championship.joinreal.event.dto.event.EventDTO;
import ru.championship.joinreal.event.dto.event.EventRequest;
import ru.championship.joinreal.event.entity.Event;

import java.util.*;
import java.util.stream.Collectors;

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
    @Mapping(target = "favourite", ignore = true)
    EventDTO toDTO(Event event);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void patchEntity(@MappingTarget Event event, EventRequest req);

    default Set<String> map(List<String> tags) {
        if (tags == null) {
            return new HashSet<>();
        }
        return tags.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }

    default List<String> map(Set<String> tags) {
        if (tags == null) {
            return null;
        }
        return new ArrayList<>(tags);
    }
}