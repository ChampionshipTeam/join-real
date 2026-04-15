package ru.championship.joinreal.event.dto.event;

import com.fasterxml.jackson.annotation.JsonFormat;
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
@Schema(description = "Запрос на создание или обновление мероприятия")
public class EventRequest {

    @JsonProperty("title")
    @Schema(description = "Название мероприятия", example = "Футбол на ВДНХ")
    @NotBlank(message = "Title is required")
    private String title;

    @JsonProperty("description")
    @Schema(description = "Описание мероприятия", example = "Турнир для любителей, 5x5, открытый формат", nullable = true)
    private String description;

    @JsonProperty("city")
    @Schema(description = "Город", example = "Москва")
    @NotBlank(message = "City is required")
    private String city;

    @JsonProperty("event_date")
    @Schema(description = "Дата мероприятия", example = "2026-04-15")
    @NotNull(message = "Event date is required")
    @FutureOrPresent(message = "Event date must be today or in the future")
    private LocalDate eventDate;

    @JsonProperty("start_time")
    @Schema(description = "Время начала", example = "18:00")
    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @JsonProperty("end_time_approx")
    @Schema(description = "Примерное время окончания", example = "20:00")
    private LocalTime endTimeApprox;

    @JsonProperty("required_participants")
    @Schema(description = "Необходимое количество участников", example = "10")
    @NotNull(message = "Required participants is required")
    @Positive(message = "Required participants must be positive number")
    private Integer requiredParticipants;

    @JsonProperty("visibility")
    @Schema(description = "Видимость мероприятия", example = "PUBLIC")
    @NotNull(message = "Visibility is required")
    private Visibility visibility;

    @JsonProperty("tags")
    @Schema(description = "Список тегов")
    private List<String> tags;
}