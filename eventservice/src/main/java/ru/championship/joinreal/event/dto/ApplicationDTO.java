package ru.championship.joinreal.event.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ApplicationDTO {
    private long applicationId;
    private long eventId;
    private String eventName;
    private long userId;
    private String reason;

    public ApplicationDTO(long applicationId, long eventId, String eventName, long userId) {
        this.applicationId = applicationId;
        this.eventId = eventId;
        this.eventName = eventName;
        this.userId = userId;
    }
}
