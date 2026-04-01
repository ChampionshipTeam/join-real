package ru.championship.joinreal.event.dto.creatorsub;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class SubscriberDTO {
    private final Long id;
    private final Long subscriberId;
    private final Instant createdAt;
}
