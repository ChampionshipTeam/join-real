package ru.championship.joinreal.event.service.kafka;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.championship.joinreal.event.entity.CreatorSubscription;

@RequiredArgsConstructor
@Getter
public class EventCreatedSubscription {
    private final CreatorSubscription creatorSubscription;
}
