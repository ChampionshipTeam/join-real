package ru.championship.joinreal.event.service.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.championship.joinreal.event.entity.Application;
import ru.championship.joinreal.event.service.EventService;

@AllArgsConstructor
@Getter
public class EventCreatedApplication {
    private final Application application;
    private final EventService eventService;
}
