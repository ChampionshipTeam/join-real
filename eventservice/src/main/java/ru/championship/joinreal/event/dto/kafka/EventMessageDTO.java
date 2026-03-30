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
    @JsonProperty("event_id")
    private String id;

    @JsonProperty("event_name")
    private String eventName;

    @JsonProperty("owner_id")
    private long ownerId;

    @JsonProperty("status")
    private EventStatus status;

    @JsonProperty("created_at")
    private Instant createdAt;
}
