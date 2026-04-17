package ru.championship.joinreal.event.dto.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
@Schema(description = "Ответ с лентой мероприятий (пагинированный список)")
public class EventFeedResponse {

    @JsonProperty("events")
    @Schema(description = "Список мероприятий для отображения в ленте", implementation = EventDTO.class)
    private List<EventDTO> events;
}