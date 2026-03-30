package ru.championship.joinreal.event.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import ru.championship.joinreal.event.entity.enums.ApplicationStatus;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Данные заявки на участие в мероприятии")
public class ApplicationDTO {

    @JsonProperty("id")
    @Schema(description = "Уникальный идентификатор заявки", example = "12345", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @JsonProperty("event_id")
    @Schema(description = "ID мероприятия, на которое подана заявка", example = "789")
    private Long eventId;

    @JsonProperty("user_id")
    @Schema(description = "ID пользователя, подавшего заявку", example = "456", accessMode = Schema.AccessMode.READ_ONLY)
    private Long userId;

    @JsonProperty("status")
    @Schema(description = "Текущий статус заявки", example = "PENDING", allowableValues = {"PENDING", "APPROVED", "REJECTED", "CANCELLED"})
    private ApplicationStatus status;

    @JsonProperty("comment")
    @Schema(description = "Комментарий от организатора или заявителя", example = "С радостью приму участие!", nullable = true)
    private String comment;

    @JsonProperty("created_at")
    @Schema(description = "Дата и время создания заявки в формате ISO 8601", example = "2024-03-15T10:30:00Z", accessMode = Schema.AccessMode.READ_ONLY)
    private Instant createdAt;
}