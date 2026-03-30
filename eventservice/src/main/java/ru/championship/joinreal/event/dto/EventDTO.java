package ru.championship.joinreal.event.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import ru.championship.joinreal.event.entity.enums.EventStatus;
import ru.championship.joinreal.event.entity.enums.Visibility;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Детальная информация о мероприятии")
public class EventDTO {

    @JsonProperty("id")
    @Schema(description = "Уникальный идентификатор мероприятия", example = "101", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @JsonProperty("title")
    @Schema(description = "Название мероприятия", example = "Турнир по футболу 5x5")
    private String title;

    @JsonProperty("city")
    @Schema(description = "Город проведения", example = "Москва")
    private String city;

    @JsonProperty("event_date")
    @Schema(description = "Дата проведения мероприятия (формат YYYY-MM-DD)", example = "2024-06-15")
    private LocalDate eventDate;

    @JsonProperty("start_time")
    @Schema(description = "Время начала мероприятия (формат HH:MM)", example = "18:00")
    private LocalTime startTime;

    @JsonProperty("end_time_approx")
    @Schema(description = "Приблизительное время окончания (формат HH:MM)", example = "20:00", nullable = true)
    private LocalTime endTimeApprox;

    @JsonProperty("required_participants")
    @Schema(description = "Необходимое количество участников для старта", example = "10", minimum = "1")
    private Integer requiredParticipants;

    @JsonProperty("owner_id")
    @Schema(description = "ID владельца (организатора) мероприятия", example = "55", accessMode = Schema.AccessMode.READ_ONLY)
    private Long ownerId;

    @JsonProperty("status")
    @Schema(description = "Текущий статус мероприятия", example = "OPEN", allowableValues = {"DRAFT", "OPEN", "CLOSED", "COMPLETED", "CANCELLED"})
    private EventStatus status;

    @JsonProperty("visibility")
    @Schema(description = "Видимость мероприятия", example = "PUBLIC", allowableValues = {"PUBLIC", "PRIVATE", "FRIENDS_ONLY"})
    private Visibility visibility;

    @JsonProperty("tags")
    @Schema(description = "Список тегов для категоризации", example = "[\"спорт\", \"футбол\", \"любители\"]")
    private List<String> tags;

    @JsonProperty("created_at")
    @Schema(description = "Дата и время создания записи (ISO 8601)", example = "2024-05-01T12:00:00Z", accessMode = Schema.AccessMode.READ_ONLY)
    private Instant createdAt;
}