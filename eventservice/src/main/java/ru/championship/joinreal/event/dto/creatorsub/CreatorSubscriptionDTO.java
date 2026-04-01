package ru.championship.joinreal.event.dto.creatorsub;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class CreatorSubscriptionDTO {
    private final Long id;
    private final Long creatorId;
    private final Instant createdAt;
}

