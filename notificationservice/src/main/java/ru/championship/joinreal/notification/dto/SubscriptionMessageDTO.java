package ru.championship.joinreal.notification.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
