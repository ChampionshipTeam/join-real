package ru.championship.joinreal.event.service.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.championship.joinreal.event.entity.Event;

@AllArgsConstructor
@Getter
public class EventCreatedEvent {
    private final Event event;
    private final Long subscriberId;
}