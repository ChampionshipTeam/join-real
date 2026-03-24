package ru.championship.joinreal.event.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class EventFeedResponse {
    private List<EventDTO> events;
}