package ru.championship.joinreal.event.dto.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.championship.joinreal.event.entity.enums.EventStatus;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EventMessageDTO {
    @JsonProperty("event-id")
    private String id;

    @JsonProperty("event-name")
    private String eventName;

    @JsonProperty("owner-id")
    private long ownerId;

    @JsonProperty("status")
    private EventStatus status;

    @JsonProperty("created-at")
    private Instant createdAt;
}
