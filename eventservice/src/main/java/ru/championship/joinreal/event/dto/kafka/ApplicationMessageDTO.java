package ru.championship.joinreal.event.dto.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApplicationMessageDTO {
    @JsonProperty("application-id")
    private String id;

    @JsonProperty("event-id")
    private long eventId;

    @JsonProperty("event-name")
    private String eventName;

    @JsonProperty("status")
    private ApplicationStatus status;

    @JsonProperty("owner-id")
    private long ownerId;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("created-at")
    private Instant createdAt;
}
