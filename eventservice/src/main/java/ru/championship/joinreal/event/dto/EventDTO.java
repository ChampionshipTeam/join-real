package ru.championship.joinreal.event.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EventDTO {
    private long eventId;
    private String eventName;
    private long userId;
    private String reason;

    public EventDTO(long eventId, String eventName, long userId) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.userId = userId;
    }
}
