package ru.championship.joinreal.event.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.championship.joinreal.event.entity.Application;

@AllArgsConstructor
@Getter
public class EventCreatedApplication {
    private final Application application;
    private final EventService eventService;
}
