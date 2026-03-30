package ru.championship.joinreal.notification.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EventMessageDTO {
    @JsonProperty("event_id")
    private String id;

    @JsonProperty("event_name")
    private String eventName;

    @JsonProperty("owner_id")
    private long ownerId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("created_at")
    private Instant createdAt;
}
