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
    @JsonProperty("application_id")
    private String id;

    @JsonProperty("event_name")
    private String eventName;

    @JsonProperty("event_owner_id")
    private long eventOwnerId;

    @JsonProperty("status")
    private ApplicationStatus status;

    @JsonProperty("owner_id")
    private long ownerId;

    @JsonProperty("reason")
    private String reason;

    @JsonProperty("created_at")
    private Instant createdAt;
}
