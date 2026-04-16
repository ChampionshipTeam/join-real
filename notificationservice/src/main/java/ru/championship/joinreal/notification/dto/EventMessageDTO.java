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
public class EventMessageDTO {
    @JsonProperty("event_id")
    private long eventId;

    @JsonProperty("event_name")
    private String eventName;

    @JsonProperty("owner_id")
    private long ownerId;

    @JsonProperty("subscriber_id")
    private long subscriberId;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;
}
