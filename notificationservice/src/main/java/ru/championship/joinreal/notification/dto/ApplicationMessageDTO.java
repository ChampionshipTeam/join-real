package ru.championship.joinreal.notification.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.OffsetDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApplicationMessageDTO {
    @JsonProperty("event_id")
    private long eventId;

    @JsonProperty("event_name")
    private String eventName;

    @JsonProperty("event_owner_id")
    private long eventOwnerId;

    @JsonProperty("owner_id")
    private long ownerId;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;
}
