package ru.championship.joinreal.event.dto.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.OffsetDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SubscriptionMessageDTO {

    @JsonProperty("creator_id")
    private long creatorId;

    @JsonProperty("subscriber_id")
    private long subscriberId;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;
}
