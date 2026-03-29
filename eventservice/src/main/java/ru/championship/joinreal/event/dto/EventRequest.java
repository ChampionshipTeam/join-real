package ru.championship.joinreal.event.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import ru.championship.joinreal.event.entity.enums.Visibility;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRequest {

    @JsonProperty("title")
    @Schema(description = "Название мероприятия")
    @NotBlank(message = "Title is required")
    private String title;

    @JsonProperty("city")
    @Schema(description = "Город")
    @NotBlank(message = "City is required")
    private String city;

    @JsonProperty("eventDate")
    @Schema(description = "Дата мероприятия")
    @NotNull(message = "Event date is required")
    @FutureOrPresent(message = "Event date must be today or in the future")
    private LocalDate eventDate;

    @JsonProperty("startTime")
    @Schema(description = "Время начала")
    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @JsonProperty("endTimeApprox")
    @Schema(description = "Примерное время окончания")
    @NotNull(message = "End time approx is required")
    private LocalTime endTimeApprox;

    @JsonProperty("requiredParticipants")
    @Schema(description = "Необходимое количество участников")
    @NotNull
    @Positive(message = "Required participants must be positive")
    private Integer requiredParticipants;

    @JsonProperty("visibility")
    @Schema(description = "Видимость мероприятия")
    @NotNull(message = "Visibility is required")
    private Visibility visibility;

    @JsonProperty("tags")
    @Schema(description = "Теги")
    private List<String> tags;
}